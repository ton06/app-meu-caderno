package io.github.ton06.caderno.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class TelaNotasTest {
    @get:Rule
    val regra = createComposeRule()

    private lateinit var banco: BancoCaderno
    private lateinit var vm: NotasViewModel

    @Before
    fun abrir() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        vm = NotasViewModel(RepositorioDeNotas(banco.notas()), MutableStateFlow(ESPACO_APARELHO))
        regra.setContent { TemaCaderno(escuro = false) { TelaPrincipal(vm) } }
    }

    @After
    fun fechar() = banco.close()

    private fun esperarTexto(texto: String) =
        regra.waitUntil(5_000) { regra.onAllNodes(hasText(texto)).fetchSemanticsNodes().isNotEmpty() }

    private fun esperarSumir(texto: String) =
        regra.waitUntil(5_000) { regra.onAllNodes(hasText(texto)).fetchSemanticsNodes().isEmpty() }

    @Test
    fun escreverGuardarEExcluir() {
        regra.onNodeWithText("Seu caderno começa aqui.").assertIsDisplayed()
        regra.onNodeWithText(FRASE_DO_EDITOR).performClick()
        regra.onNodeWithTag("editor").performTextInput("oi #ideia")
        regra.onNodeWithText("Guardar").performClick()
        esperarTexto("#ideia")
        regra.onNodeWithText("oi #ideia").assertIsDisplayed()

        regra.onNodeWithText("Excluir").performClick()
        regra.onNodeWithText("Cancelar").performClick()
        regra.onNodeWithText("oi #ideia").assertIsDisplayed()

        regra.onNodeWithText("Excluir").performClick()
        regra.onNodeWithText("Excluir esta nota? Esta ação não pode ser desfeita.").assertIsDisplayed()
        regra.onAllNodes(hasText("Excluir"))[1].performClick()
        esperarSumir("oi #ideia")
        esperarTexto("Seu caderno começa aqui.")
    }

    @Test
    fun toqueDuploNaoDuplica() {
        regra.onNodeWithText(FRASE_DO_EDITOR).performClick()
        regra.onNodeWithTag("editor").performTextInput("uma vez")
        regra.runOnIdle { vm.guardar(); vm.guardar() }
        regra.waitUntil(5_000) { regra.onAllNodesWithTag("editor").fetchSemanticsNodes().isEmpty() }
        esperarTexto("uma vez")
        regra.waitForIdle()
        regra.onAllNodes(hasText("uma vez")).assertCountEquals(1)
    }

    @Test
    fun guardarDesabilitadoComTextoVazio() {
        regra.onNodeWithText(FRASE_DO_EDITOR).performClick()
        regra.onNodeWithTag("editor").performTextInput("   ")
        regra.onNodeWithText("Guardar").assertIsNotEnabled()
        regra.onNodeWithText("Seu caderno começa aqui.").assertExists()
    }
}
