package io.github.ton06.caderno.ui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class BarraDeFormatacaoTest {
    @get:Rule
    val regra = createComposeRule()

    private lateinit var banco: BancoCaderno
    private lateinit var vm: NotasViewModel

    @Before
    fun abrir() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        vm = NotasViewModel(RepositorioDeNotas(banco.notas()), MutableStateFlow(ESPACO_APARELHO))
        regra.setContent { TemaCaderno(Tema.CLARO) { TelaPrincipal(vm) } }
        regra.waitUntil(5_000) { !vm.editor.value.restaurando }
    }

    @After
    fun fechar() = banco.close()

    @Test
    fun barraRecolhidaAbreEFormata() {
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.onNodeWithContentDescription("Negrito").assertDoesNotExist()
        regra.onNodeWithContentDescription("Mostrar formatação").performClick()
        regra.runOnIdle { vm.digitar(TextFieldValue("abc", TextRange(1, 2))) }
        regra.onNodeWithContentDescription("Negrito").performClick()
        regra.runOnIdle {
            assertEquals("a**b**c", vm.editor.value.texto.text)
            assertEquals(TextRange(3, 4), vm.editor.value.texto.selection)
        }
        regra.onNodeWithContentDescription("Ocultar formatação").performClick()
        regra.onNodeWithContentDescription("Negrito").assertDoesNotExist()
    }

    @Test
    fun ctrlNAbreECtrlEnterGuarda() {
        regra.onNodeWithTag("raiz").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.N) } }
        regra.runOnIdle { assertTrue(vm.editor.value.aberto) }
        regra.onNodeWithTag("editor").performTextInput("pelo teclado")
        regra.onNodeWithTag("editor").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Enter) } }
        // O texto também está no editor; esperar o editor fechar evita passar antes de guardar.
        regra.waitUntil(5_000) { regra.onAllNodesWithTag("editor").fetchSemanticsNodes().isEmpty() }
        regra.waitUntil(5_000) { regra.onAllNodes(hasText("pelo teclado")).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun ctrlBNoEditor() {
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.runOnIdle { vm.digitar(TextFieldValue("x", TextRange(0, 1))) }
        regra.onNodeWithTag("editor").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.B) } }
        regra.runOnIdle { assertEquals("**x**", vm.editor.value.texto.text) }
    }

    @Test
    fun barraParaBuscar() {
        regra.onNodeWithTag("raiz").performKeyInput { pressKey(Key.Slash) }
        regra.onNodeWithText("Buscar nas notas").assertIsFocused()
    }

    @Test
    fun digitarAlemDoLimiteERecusado() {
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.runOnIdle {
            vm.digitar(TextFieldValue("a".repeat(20_000)))
            vm.digitar(TextFieldValue("a".repeat(20_001)))
            assertEquals(20_000, vm.editor.value.texto.text.length)
        }
    }

    @Test
    fun ctrlNComTextoNaoGuardadoPergunta() {
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.onNodeWithTag("editor").performTextInput("rascunho")
        regra.onNodeWithTag("editor").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.N) } }
        regra.onNodeWithText(PERGUNTA_DE_DESCARTE).assertExists()
        regra.runOnIdle { assertEquals("rascunho", vm.editor.value.texto.text) }
    }
}
