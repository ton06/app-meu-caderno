package io.github.ton06.caderno.sinc

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.TAG_DE_CONFLITO
import io.github.ton06.caderno.rede.AbrirConexao
import io.github.ton06.caderno.rede.ClienteMemos
import io.github.ton06.caderno.rede.ErroDoServidor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.UUID

/**
 * A5: o motor contra um Memos 26.11.3 de verdade. Roda só com `MEMOS_URL`
 * (no CI, o contêiner de serviço; local, um contêiner descartável).
 */
@RunWith(RobolectricTestRunner::class)
class MemosRealTest {
    private val url = System.getenv("MEMOS_URL").orEmpty()
    private val espaco = "servidor:real"
    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private lateinit var api: ClienteMemos
    private lateinit var sinc: Sincronizador

    @Before
    fun abrir() {
        assumeTrue("MEMOS_URL não definido; teste com Memos real pulado", url.isNotEmpty())
        val anonimo = ClienteMemos(url, AbrirConexao.https(null))
        try {
            anonimo.chamar("POST", "/api/users", JSONObject().put("username", USUARIO).put("password", SENHA).put("role", "ADMIN"))
        } catch (_: ErroDoServidor) {
            // o primeiro usuário já existe (outro teste desta execução criou)
        }
        val entrada = anonimo.entrarComSenha(USUARIO, SENHA)
        api = ClienteMemos(url, AbrirConexao.https(null), entrada.token)
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas())
        sinc = Sincronizador(banco.notas(), api)
        api.listar().forEach { api.excluir(it.id) }
    }

    @After
    fun fechar() {
        if (::banco.isInitialized) banco.close()
    }

    @Test
    fun pontaAPonta() = runTest {
        assertTrue(api.versao().startsWith("26.11."))

        val n = repo.criar(espaco, "criada no aparelho #teste")!!
        repo.fixar(espaco, n.id, true)
        sinc.sincronizar(espaco)
        val remota = api.obter(n.id)!!
        assertEquals("criada no aparelho #teste", remota.conteudo)
        assertTrue("a fixação chega com o PATCH depois da criação", remota.fixada)
        assertEquals(n.criadaEm / 1000, remota.criadaEm / 1000)

        api.atualizar(n.id, "editada na web", true)
        sinc.sincronizar(espaco)
        assertEquals("editada na web", repo.notas(espaco).first().single().conteudo)

        repo.editar(espaco, n.id, "versão do aparelho")
        api.atualizar(n.id, "versão da web", true)
        val r = sinc.sincronizar(espaco)
        assertEquals(1, r.copias)
        val remotas = api.listar().map { it.conteudo }.toSet()
        assertEquals(setOf("versão do aparelho", "versão da web\n\n$TAG_DE_CONFLITO"), remotas)

        repo.notas(espaco).first().forEach { repo.excluir(espaco, it.id) }
        sinc.sincronizar(espaco)
        assertTrue(api.listar().isEmpty())
        assertNull(api.obter(n.id))
        assertEquals(0, banco.notas().pendentes(espaco).first())
    }

    @Test
    fun idRepetidoResponde409() {
        val id = UUID.randomUUID().toString()
        api.criar(id, "uma", false, System.currentTimeMillis())
        var erro: ErroDoServidor? = null
        try {
            api.criar(id, "duas", false, System.currentTimeMillis())
        } catch (e: ErroDoServidor) {
            erro = e
        }
        assertEquals(ErroDoServidor.JaExiste, erro)
        assertFalse(api.listar().any { it.conteudo == "duas" })
    }

    private companion object {
        const val USUARIO = "caderno-ci"
        const val SENHA = "senha-de-teste-ci"
    }
}
