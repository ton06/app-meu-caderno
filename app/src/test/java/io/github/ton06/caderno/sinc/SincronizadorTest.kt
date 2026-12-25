package io.github.ton06.caderno.sinc

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.Rascunho
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.Nota
import io.github.ton06.caderno.dominio.TAG_DE_CONFLITO
import io.github.ton06.caderno.rede.ErroDoServidor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SincronizadorTest {
    private val espaco = "servidor:teste"
    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private lateinit var memos: MemosFalso
    private lateinit var sinc: Sincronizador
    private var agora = 5_000_000L
    private var ids = 0

    @Before
    fun abrir() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas(), relogio = { agora++ }, novoId = { "local${++ids}" })
        memos = MemosFalso()
        sinc = Sincronizador(banco.notas(), memos, novoId = { "copia${++ids}" })
    }

    @After
    fun fechar() = banco.close()

    private suspend fun locais(): List<Nota> = repo.notas(espaco).first().sortedBy { it.id }
    private suspend fun sincronizar() = sinc.sincronizar(espaco)
    private suspend fun pendentes() = banco.notas().pendentes(espaco).first()

    @Test
    fun notaNovaSobeComMesmoIdEDataOriginal() = runTest {
        val n = repo.criar(espaco, "offline")!!
        repo.fixar(espaco, n.id, true)
        sincronizar()
        val r = memos.notas.getValue(n.id)
        assertEquals("offline", r.conteudo)
        assertTrue(r.fixada)
        assertEquals(n.criadaEm, r.criadaEm)
        assertEquals(0, pendentes())
    }

    @Test
    fun notaDaWebChega() = runTest {
        memos.webCriar("w1", "da web")
        sincronizar()
        assertEquals(listOf("da web"), locais().map { it.conteudo })
        assertEquals(0, pendentes())
    }

    @Test
    fun edicaoLocalSobe() = runTest {
        val n = repo.criar(espaco, "a")!!
        sincronizar()
        repo.editar(espaco, n.id, "b")
        sincronizar()
        assertEquals("b", memos.notas.getValue(n.id).conteudo)
        assertEquals(0, pendentes())
    }

    @Test
    fun edicaoDaWebChegaMesmoSemUpdateTimeNovo() = runTest {
        memos.webCriar("w1", "a")
        sincronizar()
        memos.webEditar("w1", "b")
        memos.webFixar("w1", true)
        sincronizar()
        assertEquals("b", locais().single().conteudo)
        assertTrue(locais().single().fixada)
    }

    @Test
    fun exclusaoLocalSobe() = runTest {
        val n = repo.criar(espaco, "a")!!
        sincronizar()
        repo.excluir(espaco, n.id)
        sincronizar()
        assertFalse(n.id in memos.notas)
        assertNull(banco.notas().buscar(espaco, n.id))
    }

    @Test
    fun exclusaoOfflineContraEdicaoRemotaAEdicaoVence() = runTest {
        val n = repo.criar(espaco, "a")!!
        sincronizar()
        repo.excluir(espaco, n.id)
        memos.webEditar(n.id, "editada na web")
        val r = sincronizar()
        assertEquals(listOf("editada na web"), locais().map { it.conteudo })
        assertEquals(listOf(AVISO_NOTA_VOLTOU), r.avisos)
        assertEquals("editada na web", memos.notas.getValue(n.id).conteudo)
    }

    @Test
    fun excluidaNaWebSaiDoAparelho() = runTest {
        memos.webCriar("w1", "a")
        memos.webCriar("w2", "b")
        sincronizar()
        memos.webExcluir("w1")
        memos.webArquivar("w2")
        sincronizar()
        assertTrue(locais().isEmpty())
    }

    @Test
    fun excluidaNaWebComEdicaoLocalVolta() = runTest {
        memos.webCriar("w1", "a")
        sincronizar()
        repo.editar(espaco, "w1", "editada offline")
        memos.webExcluir("w1")
        sincronizar()
        assertEquals("editada offline", memos.notas.getValue("w1").conteudo)
        assertEquals(listOf("editada offline"), locais().map { it.conteudo })
    }

    @Test
    fun conflitoGuardaAsDuasVersoes() = runTest {
        val n = repo.criar(espaco, "base")!!
        sincronizar()
        repo.editar(espaco, n.id, "versão do aparelho")
        memos.webEditar(n.id, "versão da web")
        val r = sincronizar()
        assertEquals(1, r.copias)
        val conteudos = locais().map { it.conteudo }.toSet()
        assertEquals(setOf("versão do aparelho", "versão da web\n\n$TAG_DE_CONFLITO"), conteudos)
        assertEquals(conteudos, memos.notas.values.map { it.conteudo }.toSet())
        assertEquals(0, pendentes())
    }

    @Test
    fun mesmaEdicaoNasDuasPontasNaoEConflito() = runTest {
        val n = repo.criar(espaco, "base")!!
        sincronizar()
        repo.editar(espaco, n.id, "igual")
        memos.webEditar(n.id, "igual")
        assertEquals(0, sincronizar().copias)
        assertEquals(1, memos.notas.size)
    }

    @Test
    fun quedaDepoisDeCriarNaoDuplica() = runTest {
        val n = repo.criar(espaco, "a")!!
        memos.falharEm = 2 // 1 = listar, 2 = criar (executa e cai)
        assertThrows(ErroDoServidor.Inacessivel::class.java) { kotlinx.coroutines.runBlocking { sincronizar() } }
        assertEquals(1, pendentes())
        memos.falharEm = null
        sincronizar()
        assertEquals(listOf(n.id), memos.notas.keys.toList())
        assertEquals(1, locais().size)
        assertEquals(0, pendentes())
    }

    @Test
    fun quedaEntreCriarEFixarAplicaAFixacaoDepois() = runTest {
        val n = repo.criar(espaco, "a")!!
        repo.fixar(espaco, n.id, true)
        memos.falharEm = 2
        runCatching { sincronizar() }
        memos.notas[n.id] = memos.notas.getValue(n.id).copy(fixada = false) // o PATCH da fixação não chegou
        memos.falharEm = null
        sincronizar()
        assertTrue(memos.notas.getValue(n.id).fixada)
        assertEquals(1, locais().size)
    }

    @Test
    fun rascunhoNaoVaiParaOServidor() = runTest {
        val n = repo.criar(espaco, "a")!!
        sincronizar()
        repo.preservar(espaco, Rascunho("a b", n))
        val r = sincronizar()
        assertEquals(0, r.enviadas)
        assertEquals(1, memos.notas.size)
        assertEquals("a", memos.notas.getValue(n.id).conteudo)
        assertEquals(0, pendentes())
        assertEquals(listOf("a"), locais().map { it.conteudo })
    }

    @Test
    fun edicaoDuranteASincronizacaoContinuaPendente() = runTest {
        val n = repo.criar(espaco, "a")!!
        sincronizar()
        repo.editar(espaco, n.id, "b")
        val api = object : ApiDeNotas by memos {
            override fun atualizar(id: String, conteudo: String, fixada: Boolean): NotaRemota {
                val r = memos.atualizar(id, conteudo, fixada)
                kotlinx.coroutines.runBlocking { repo.editar(espaco, id, "c, escrita durante o envio") }
                return r
            }
        }
        Sincronizador(banco.notas(), api).sincronizar(espaco)
        assertEquals("c, escrita durante o envio", locais().single().conteudo)
        assertEquals(1, pendentes())
        sincronizar()
        assertEquals("c, escrita durante o envio", memos.notas.getValue(n.id).conteudo)
    }
}
