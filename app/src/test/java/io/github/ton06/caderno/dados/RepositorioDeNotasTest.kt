package io.github.ton06.caderno.dados

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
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
        assertTrue(repo.editar(ESPACO_APARELHO, nota.id, " b "))
        val editada = repo.notas(ESPACO_APARELHO).first().single()
        assertEquals("b", editada.conteudo)
        assertEquals(1_000L, editada.criadaEm)
        assertEquals(2_000L, editada.atualizadaEm)
    }

    @Test
    fun editarParaVazioNaoApaga() = runTest {
        val nota = repo.criar(ESPACO_APARELHO, "a")!!
        assertEquals(false, repo.editar(ESPACO_APARELHO, nota.id, "  "))
        assertEquals("a", repo.notas(ESPACO_APARELHO).first().single().conteudo)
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
