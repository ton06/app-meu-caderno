package io.github.ton06.caderno.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.Armazem
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
import io.github.ton06.caderno.dominio.Gamificacao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.core.app.ActivityOptionsCompat
import io.github.ton06.caderno.dados.FotoDePerfil
import org.junit.rules.TemporaryFolder
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class TelaPerfilTest {
    @get:Rule
    val regra = createComposeRule()

    @get:Rule
    val pasta = TemporaryFolder()

    /** O seletor do Android, que responde na hora com a foto de `uri`. */
    private val uri = Uri.parse("content://fotos/1")
    private val galeria = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
                dispatchResult(requestCode, uri)
            }
        }
    }

    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private val armazem = object : Armazem {
        val dados = mutableMapOf<String, String>()
        override fun ler(chave: String) = dados[chave]
        override fun gravar(chave: String, valor: String) { dados[chave] = valor }
    }

    @Before
    fun preparar() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas())
        runBlocking { repeat(9) { repo.criar(ESPACO_APARELHO, "nota $it") } }
    }

    private fun abrir(bloqueio: Boolean? = null, aoMudarBloqueio: () -> Unit = {}) {
        val vm = NotasViewModel(repo, MutableStateFlow(ESPACO_APARELHO))
        val foto = FotoViewModel(FotoDePerfil(pasta.root))
        regra.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides galeria) {
                TemaCaderno(Tema.CLARO) {
                    TelaPrincipal(vm, presenca = armazem, foto = foto, bloqueio = bloqueio, aoMudarBloqueio = aoMudarBloqueio)
                }
            }
        }
        regra.waitUntil(5_000) { !vm.editor.value.restaurando }
        regra.onNodeWithText("Perfil").performClick()
        // TelaPerfil não desenha nada enquanto vm.todas não carrega. Espera o
        // Perfil renderizar; consultar a semântica faz a fila principal andar
        // no Robolectric.
        regra.waitUntil(5_000) {
            regra.onAllNodesWithText("Nível 2 · Rabiscador").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @After
    fun fechar() = banco.close()

    @Test
    fun noveNotasMostramCadernoAbertoComoProxima() {
        abrir()
        regra.onNodeWithText("Só no aparelho").assertIsDisplayed()
        regra.onNodeWithText("Nível 2 · Rabiscador").assertIsDisplayed()
        regra.onNodeWithText("Caderno aberto").assertIsDisplayed()
        regra.onNodeWithText("9 de 10 · faltam 1 nota").assertIsDisplayed()
    }

    @Test
    fun primeiraAberturaNaoMarcaNovaEDepoisMarcaUmaVez() {
        abrir()
        regra.waitForIdle()
        regra.onNode(hasScrollAction()).performScrollToIndex(16)
        regra.onNodeWithText("Primeira página", useUnmergedTree = true).assertExists()
        regra.onNodeWithText("Primeira página · nova").assertDoesNotExist()
        assertEquals(listOf("first-note"), Gamificacao.lerVistas(armazem))
        runBlocking { repo.criar(ESPACO_APARELHO, "décima") }
        // Buscar a árvore de semântica faz a fila principal andar no Robolectric.
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasScrollAction()).fetchSemanticsNodes()
            "notes-10" in Gamificacao.lerVistas(armazem)
        }
        regra.onNode(hasScrollAction()).performScrollToIndex(16)
        regra.onNodeWithText("Caderno aberto · nova", useUnmergedTree = true).assertExists()
        assertEquals(emptyList<String>(), Gamificacao.novasConquistas(armazem, listOf("first-note", "notes-10")))
    }

    @Test
    fun escolherERemoverAFoto() {
        abrir()
        val png = ByteArrayOutputStream().also {
            Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it)
        }.toByteArray()
        val conteudo = ApplicationProvider.getApplicationContext<Context>().contentResolver
        shadowOf(conteudo).registerInputStream(uri, png.inputStream())

        regra.onNodeWithText("S").assertExists()
        regra.onNodeWithContentDescription("Escolher foto de perfil").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasContentDescription("Foto de perfil: trocar ou remover")).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithText("S").assertDoesNotExist()

        regra.onNodeWithContentDescription("Foto de perfil: trocar ou remover").performClick()
        regra.onNodeWithText("Trocar foto").assertIsDisplayed()
        regra.onNodeWithText("Remover foto").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasContentDescription("Escolher foto de perfil")).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithText("S").assertExists()
    }

    @Test
    fun opcaoDeBloqueioMostraEstadoETextosEPedeMudanca() {
        var pedidos = 0
        abrir(bloqueio = false) { pedidos++ }
        regra.onNodeWithText("Bloqueio do app").assertIsDisplayed()
        regra.onNodeWithText(
            "Pede para confirmar sua identidade com os métodos do aparelho, como digital, desenho, PIN ou senha. Capturas de tela ficam impedidas.",
        ).assertIsDisplayed()
        val opcao = regra.onNodeWithContentDescription("Bloqueio do app")
        opcao.assertIsOff()
        opcao.performClick()
        assertEquals(1, pedidos)
        opcao.assertIsOff()
    }

    @Test
    fun opcaoDeBloqueioLigadaApareceMarcada() {
        abrir(bloqueio = true)
        regra.onNodeWithContentDescription("Bloqueio do app").assertIsOn()
    }

    @Test
    fun semParametroDeBloqueioAOpcaoNaoAparece() {
        abrir()
        regra.onNodeWithText("Bloqueio do app").assertDoesNotExist()
        regra.onNodeWithContentDescription("Bloqueio do app").assertDoesNotExist()
    }
}
