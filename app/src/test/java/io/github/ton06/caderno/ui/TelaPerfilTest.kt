package io.github.ton06.caderno.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.junit4.createComposeRule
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

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class TelaPerfilTest {
    @get:Rule
    val regra = createComposeRule()

    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private val armazem = object : Armazem {
        val dados = mutableMapOf<String, String>()
        override fun ler(chave: String) = dados[chave]
        override fun gravar(chave: String, valor: String) { dados[chave] = valor }
    }

    @Before
    fun abrir() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas())
        runBlocking { repeat(9) { repo.criar(ESPACO_APARELHO, "nota $it") } }
        val vm = NotasViewModel(repo, MutableStateFlow(ESPACO_APARELHO))
        regra.setContent { TemaCaderno(Tema.CLARO) { TelaPrincipal(vm, presenca = armazem) } }
        regra.onNodeWithText("Perfil").performClick()
    }

    @After
    fun fechar() = banco.close()

    @Test
    fun noveNotasMostramCadernoAbertoComoProxima() {
        regra.onNodeWithText("Só no aparelho").assertIsDisplayed()
        regra.onNodeWithText("Nível 2 · Rabiscador").assertIsDisplayed()
        regra.onNodeWithText("Caderno aberto").assertIsDisplayed()
        regra.onNodeWithText("9 de 10 · faltam 1 nota").assertIsDisplayed()
    }

    @Test
    fun primeiraAberturaNaoMarcaNovaEDepoisMarcaUmaVez() {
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
}
