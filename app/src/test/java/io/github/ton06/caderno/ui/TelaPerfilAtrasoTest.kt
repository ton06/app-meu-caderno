package io.github.ton06.caderno.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.FotoDePerfil
import io.github.ton06.caderno.dados.NotaDao
import io.github.ton06.caderno.dados.NotaEntidade
import io.github.ton06.caderno.dados.RascunhoEntidade
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.Armazem
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
@OptIn(ExperimentalCoroutinesApi::class)
class TelaPerfilAtrasoTest {
    @get:Rule
    val regra = createComposeRule()

    @get:Rule
    val pasta = TemporaryFolder()

    private lateinit var banco: BancoCaderno
    private val armazem = object : Armazem {
        val dados = mutableMapOf<String, String>()
        override fun ler(chave: String) = dados[chave]
        override fun gravar(chave: String, valor: String) { dados[chave] = valor }
    }

    private fun repositorioAtrasado(liberar: CompletableDeferred<Unit>): RepositorioDeNotas {
        return RepositorioDeNotas(DaoAtrasado(banco.notas(), liberar))
    }

    @Before
    fun preparar() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
    }

    @After
    fun fechar() = banco.close()

    private fun abrir(repo: RepositorioDeNotas, bloqueio: Boolean? = null) {
        val vm = NotasViewModel(repo, MutableStateFlow(ESPACO_APARELHO))
        val foto = FotoViewModel(FotoDePerfil(pasta.root))
        regra.setContent {
            TemaCaderno(Tema.CLARO) {
                TelaPrincipal(vm, presenca = armazem, foto = foto, bloqueio = bloqueio)
            }
        }
        regra.waitUntil(5_000) { !vm.editor.value.restaurando }
        regra.onNodeWithText("Perfil").performClick()
    }

    @Test(expected = AssertionError::class)
    fun opcaoDeBloqueioSemNotasFalha() {
        val liberar = CompletableDeferred<Unit>()
        val repo = repositorioAtrasado(liberar)
        runBlocking { repeat(9) { repo.criar(ESPACO_APARELHO, "nota $it") } }

        abrir(repo, bloqueio = false)
        regra.onNodeWithText("Bloqueio do app").assertIsDisplayed()
    }

    @Test
    fun opcaoDeBloqueioComNotasLiberadasPassa() {
        val liberar = CompletableDeferred<Unit>()
        val repo = repositorioAtrasado(liberar)
        runBlocking { repeat(9) { repo.criar(ESPACO_APARELHO, "nota $it") } }

        abrir(repo, bloqueio = false)
        liberar.complete(Unit)
        regra.waitUntil(5_000) { regra.onAllNodesWithText("Bloqueio do app").fetchSemanticsNodes().isNotEmpty() }
        regra.onNodeWithText("Bloqueio do app").assertIsDisplayed()
    }
}

private class DaoAtrasado(
    private val dao: NotaDao,
    private val liberar: CompletableDeferred<Unit>,
) : NotaDao() {
    override fun visiveis(espaco: String): Flow<List<NotaEntidade>> = flow {
        liberar.await()
        emitAll(dao.visiveis(espaco))
    }

    override suspend fun todas(espaco: String): List<NotaEntidade> = dao.todas(espaco)
    override suspend fun buscar(espaco: String, id: String): NotaEntidade? = dao.buscar(espaco, id)
    override suspend fun gravar(nota: NotaEntidade) = dao.gravar(nota)
    override suspend fun apagar(espaco: String, id: String) = dao.apagar(espaco, id)
    override suspend fun marcarEnviada(espaco: String, id: String, versao: String, atualizadaEm: Long) =
        dao.marcarEnviada(espaco, id, versao, atualizadaEm)
    override fun pendentes(espaco: String): Flow<Int> = dao.pendentes(espaco)
    override suspend fun contar(espaco: String): Int = dao.contar(espaco)
    override suspend fun buscarRascunho(espaco: String): RascunhoEntidade? = dao.buscarRascunho(espaco)
    override suspend fun gravarRascunho(rascunho: RascunhoEntidade) = dao.gravarRascunho(rascunho)
    override suspend fun apagarRascunho(espaco: String) = dao.apagarRascunho(espaco)
}
