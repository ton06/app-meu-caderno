package io.github.ton06.caderno.dados

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.TAG_DE_CONFLITO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RepositorioDeNotasTest {
    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private var agora = 1_000L
    private var proximoId = 0

    @Before
    fun abrir() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas(), relogio = { agora }, novoId = { "id${++proximoId}" })
    }

    @After
    fun fechar() = banco.close()

    @Test
    fun criarGuardaAparadoComDatas() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "  oi #ideia \n")!!
        assertEquals("oi #ideia", nota.conteudo)
        val lista = repo.notas(ESPACO_APARELHO).first()
        assertEquals(listOf(nota), lista)
        assertEquals(1_000L, lista.single().criadaEm)
    }

    @Test
    fun notaVaziaNaoEGuardada() = runTest {
        assertNull(repo.criar(ESPACO_APARELHO, "   \n "))
        assertTrue(repo.notas(ESPACO_APARELHO).first().isEmpty())
    }

    @Test
    fun editarAtualizaConteudoEData() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        agora = 2_000L
        assertEquals(Edicao.ATUALIZADA, repo.editar(ESPACO_APARELHO, nota.id, " b "))
        val editada = repo.notas(ESPACO_APARELHO).first().single()
        assertEquals("b", editada.conteudo)
        assertEquals(1_000L, editada.criadaEm)
        assertEquals(2_000L, editada.atualizadaEm)
    }

    @Test
    fun editarParaVazioNaoApaga() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        assertNull(repo.editar(ESPACO_APARELHO, nota.id, "  "))
        assertEquals("a", repo.notas(ESPACO_APARELHO).first().single().conteudo)
    }

    @Test
    fun criarApagaSoORascunhoDoProprioEspaco() = runTest {
        repo.preservar(ESPACO_APARELHO, Rascunho("rascunho aqui", null))
        repo.preservar("servidor:x", Rascunho("rascunho de lá", null))
        repo.criar(ESPACO_APARELHO, "nova")
        assertNull(repo.rascunho(ESPACO_APARELHO))
        assertEquals("rascunho de lá", repo.rascunho("servidor:x")?.texto)
    }

    @Test
    fun editarApagaSoORascunhoDoProprioEspaco() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        repo.preservar(ESPACO_APARELHO, Rascunho("a b", nota))
        repo.preservar("servidor:x", Rascunho("rascunho de lá", null))
        repo.editar(ESPACO_APARELHO, nota.id, "a b", base = "a")
        assertNull(repo.rascunho(ESPACO_APARELHO))
        assertEquals("rascunho de lá", repo.rascunho("servidor:x")?.texto)
    }

    @Test
    fun falhaAoApagarRascunhoDesfazACriacao() = runTest {
        val espaco = "servidor:x"
        repo.preservar(espaco, Rascunho("texto", null))
        banco.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER recusa_apagar_rascunho BEFORE DELETE ON rascunhos " +
                "BEGIN SELECT RAISE(ABORT, 'recusa'); END",
        )
        val erro = runCatching { repo.criar(espaco, "nova") }.exceptionOrNull()
        assertTrue(erro is android.database.SQLException)
        assertTrue(repo.notas(espaco).first().isEmpty())
        assertEquals("texto", repo.rascunho(espaco)?.texto)
    }

    @Test
    fun falhaAoApagarRascunhoDesfazAEdicao() = runTest {
        val espaco = "servidor:x"
        val nota = repo.criar(espaco, "a")!!
        repo.preservar(espaco, Rascunho("a b", nota))
        banco.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER recusa_apagar_rascunho BEFORE DELETE ON rascunhos " +
                "BEGIN SELECT RAISE(ABORT, 'recusa'); END",
        )
        val erro = runCatching { repo.editar(espaco, nota.id, "a b", base = "a") }.exceptionOrNull()
        assertTrue(erro is android.database.SQLException)
        assertEquals("a", repo.notas(espaco).first().single().conteudo)
        assertEquals("a b", repo.rascunho(espaco)?.texto)
    }

    @Test
    fun editarNotaAlteradaGeraCopia() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        banco.notas().gravar(banco.notas().buscar(ESPACO_APARELHO, nota.id)!!.copy(conteudo = "a c"))
        val edicao = repo.editar(ESPACO_APARELHO, nota.id, "a b", base = "a")
        assertEquals(Edicao.COM_COPIA, edicao)
        val notas = repo.notas(ESPACO_APARELHO).first()
        assertEquals(setOf(nota.id, "id2"), notas.map { it.id }.toSet())
        assertEquals("a b", notas.single { it.id == nota.id }.conteudo)
        assertEquals("a c\n\n$TAG_DE_CONFLITO", notas.single { it.id == "id2" }.conteudo)
    }

    @Test
    fun editarComVersaoIgualNaoGeraCopia() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        assertEquals(Edicao.ATUALIZADA, repo.editar(ESPACO_APARELHO, nota.id, "a b", base = "a"))
        assertEquals(listOf("a b"), repo.notas(ESPACO_APARELHO).first().map { it.conteudo })
    }

    @Test
    fun editarComVersaoIgualAoTextoNaoGeraCopia() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        banco.notas().gravar(banco.notas().buscar(ESPACO_APARELHO, nota.id)!!.copy(conteudo = "a b"))
        assertEquals(Edicao.ATUALIZADA, repo.editar(ESPACO_APARELHO, nota.id, "a b", base = "a"))
        assertEquals(listOf("a b"), repo.notas(ESPACO_APARELHO).first().map { it.conteudo })
    }

    @Test
    fun editarNotaAusenteViraNova() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        banco.notas().apagar(ESPACO_APARELHO, nota.id)
        assertEquals(Edicao.NOTA_NOVA, repo.editar(ESPACO_APARELHO, nota.id, "a b", base = "a"))
        val nova = repo.notas(ESPACO_APARELHO).first().single()
        assertEquals("a b", nova.conteudo)
        assertNotEquals(nota.id, nova.id)
    }

    @Test
    fun editarNotaExcluidaViraNova() = runTest {
        val espaco = "servidor:x"
        val nota = repo.criar(espaco, "a")!!
        repo.excluir(espaco, nota.id)
        assertEquals(Edicao.NOTA_NOVA, repo.editar(espaco, nota.id, "a b", base = "a"))
        val nova = repo.notas(espaco).first().single()
        assertEquals("a b", nova.conteudo)
        assertNotEquals(nota.id, nova.id)
    }

    @Test
    fun rascunhoDevolveNotaComABase() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        repo.preservar(ESPACO_APARELHO, Rascunho("a b", nota))
        banco.notas().gravar(banco.notas().buscar(ESPACO_APARELHO, nota.id)!!.copy(conteudo = "a c"))
        val r = repo.rascunho(ESPACO_APARELHO)!!
        assertEquals("a b", r.texto)
        assertEquals(nota.id, r.editando?.id)
        assertEquals("a", r.editando?.conteudo)
        assertFalse(r.originalExcluida)
    }

    @Test
    fun rascunhoDeNotaNovaNaoTemNota() = runTest {
        repo.preservar(ESPACO_APARELHO, Rascunho("ideia", null))
        val r = repo.rascunho(ESPACO_APARELHO)!!
        assertEquals("ideia", r.texto)
        assertNull(r.editando)
        assertFalse(r.originalExcluida)
    }

    @Test
    fun rascunhoAvisaQueANotaOriginalSumiu() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        repo.preservar(ESPACO_APARELHO, Rascunho("a b", nota))
        banco.notas().apagar(ESPACO_APARELHO, nota.id)
        val r = repo.rascunho(ESPACO_APARELHO)!!
        assertEquals("a b", r.texto)
        assertNull(r.editando)
        assertTrue(r.originalExcluida)
    }

    @Test
    fun preservarNuloApagaORascunho() = runTest {
        repo.preservar(ESPACO_APARELHO, Rascunho("ideia", null))
        repo.preservar(ESPACO_APARELHO, null)
        assertNull(repo.rascunho(ESPACO_APARELHO))
    }

    @Test
    fun fixarEDesafixar() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        repo.fixar(ESPACO_APARELHO, nota.id, true)
        assertTrue(repo.notas(ESPACO_APARELHO).first().single().fixada)
        repo.fixar(ESPACO_APARELHO, nota.id, false)
        assertEquals(false, repo.notas(ESPACO_APARELHO).first().single().fixada)
    }

    @Test
    fun excluirNoAparelhoRemove() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        repo.excluir(ESPACO_APARELHO, nota.id)
        assertTrue(repo.notas(ESPACO_APARELHO).first().isEmpty())
        assertNull(banco.notas().buscar(ESPACO_APARELHO, nota.id))
    }

    @Test
    fun excluirNoServidorDeixaMarcaParaSincronizar() = runTest {
        val nota = repo.criar("servidor", "a")!!
        banco.notas().marcarEnviada("servidor", nota.id, "2026-12-22T09:30:52Z", nota.atualizadaEm)
        repo.excluir("servidor", nota.id)
        assertTrue(repo.notas("servidor").first().isEmpty())
        val marca = banco.notas().buscar("servidor", nota.id)!!
        assertTrue(marca.excluida && marca.pendente)
    }

    @Test
    fun excluirNoServidorAntesDeEnviarRemove() = runTest {
        val nota = repo.criar("servidor", "a")!!
        repo.excluir("servidor", nota.id)
        assertNull(banco.notas().buscar("servidor", nota.id))
    }

    @Test
    fun espacosSeparados() = runTest {
        repo.criar(ESPACO_APARELHO, "aqui")
        repo.criar("servidor", "lá")
        assertEquals(listOf("aqui"), repo.notas(ESPACO_APARELHO).first().map { it.conteudo })
        assertEquals(listOf("lá"), repo.notas("servidor").first().map { it.conteudo })
    }

    @Test
    fun alteracaoMarcaPendente() = runTest {
        val nota = repo.criar("servidor", "a")!!
        assertTrue(banco.notas().buscar("servidor", nota.id)!!.pendente)
    }
}

@RunWith(RobolectricTestRunner::class)
class MoverNotasTest {
    @Test
    fun moverDoAparelhoLevaTudoComoPendente() = runTest {
        val banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        val mudancas = mutableListOf<String>()
        val repo = RepositorioDeNotas(banco.notas(), aoMudar = { mudancas += it })
        repeat(3) { repo.criar(ESPACO_APARELHO, "nota $it") }
        assertEquals(3, repo.moverDoAparelho("servidor:x"))
        assertTrue(repo.notas(ESPACO_APARELHO).first().isEmpty())
        assertEquals(3, repo.notas("servidor:x").first().size)
        assertEquals(3, banco.notas().pendentes("servidor:x").first())
        assertEquals("servidor:x", mudancas.last())
        banco.close()
    }
}
