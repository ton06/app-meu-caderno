package io.github.ton06.caderno.sinc

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.CofreDeTeste
import io.github.ton06.caderno.dados.Configuracao
import io.github.ton06.caderno.dados.PreferenciaDeBloqueio
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.Servidor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AvisosDaSincronizacaoTest {
    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private lateinit var memos: MemosFalso
    private lateinit var sinc: Sincronizacao
    private lateinit var bloqueio: PreferenciaDeBloqueio
    private val servidor = Servidor("https://notas.exemplo", "ana", temCa = false)

    @Before
    fun abrir() {
        val app = ApplicationProvider.getApplicationContext<Context>()
        banco = Room.inMemoryDatabaseBuilder(app, BancoCaderno::class.java).allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas())
        memos = MemosFalso()
        val config = Configuracao(app.getSharedPreferences("sinc-avisos", Context.MODE_PRIVATE), CofreDeTeste())
        config.conectar(servidor, "memos_pat_de_teste", null)
        sinc = Sincronizacao(config, banco.notas()) { memos }
        bloqueio = PreferenciaDeBloqueio(app.getSharedPreferences("bloqueio-sinc", Context.MODE_PRIVATE))
    }

    @After
    fun fechar() = banco.close()

    @Test
    fun comBloqueioLigadoASincronizacaoAtualizaAsNotas() = runBlocking {
        bloqueio.ligado = true
        val nota = repo.criar(servidor.espaco, "escrita no aparelho")!!
        sinc.executar()
        assertEquals("escrita no aparelho", memos.notas.getValue(nota.id).conteudo)
        assertTrue(bloqueio.ligado)
    }

    @Test
    fun avisoSemOuvinteChegaAQuemOuvirDepoisUmaUnicaVez() = runBlocking {
        val nota = repo.criar(servidor.espaco, "base")!!
        sinc.executar()
        repo.editar(servidor.espaco, nota.id, "versão do aparelho")
        memos.webEditar(nota.id, "versão da web")
        // Ninguém coletando `mensagens` durante a sincronização.
        sinc.executar()
        val aviso = withTimeoutOrNull(2_000) { sinc.mensagens.first() }
        assertNotNull(aviso)
        assertTrue(aviso!!.contains("cópia(s) em conflito"))
        assertNull(withTimeoutOrNull(200) { sinc.mensagens.first() })
    }
}
