package io.github.ton06.caderno.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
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
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class TelaNotasTest {
    @get:Rule
    val regra = createComposeRule()

    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private lateinit var vm: NotasViewModel
    private var agora = ZonedDateTime.of(2025, 12, 5, 9, 5, 0, 0, ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Before
    fun abrir() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas(), relogio = { agora })
        vm = NotasViewModel(repo, MutableStateFlow(ESPACO_APARELHO))
        regra.setContent { TemaCaderno(Tema.CLARO) { TelaPrincipal(vm) } }
        regra.waitUntil(5_000) { !vm.editor.value.restaurando }
    }

    @After
    fun fechar() = banco.close()

    private fun esperarTexto(texto: String) =
        regra.waitUntil(5_000) { regra.onAllNodes(hasText(texto)).fetchSemanticsNodes().isNotEmpty() }

    private fun esperarSumir(texto: String) =
        regra.waitUntil(5_000) { regra.onAllNodes(hasText(texto)).fetchSemanticsNodes().isEmpty() }

    @Test
    fun escreverGuardarEExcluir() {
        regra.onNodeWithText("Meu diário de pensamentos").assertIsDisplayed()
        regra.onNodeWithText("Seu diário começa aqui.").assertIsDisplayed()
        regra.onNodeWithContentDescription("Nova nota").performClick()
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
        esperarTexto("Seu diário começa aqui.")
    }

    @Test
    fun toqueDuploNaoDuplica() {
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.onNodeWithTag("editor").performTextInput("uma vez")
        regra.runOnIdle { vm.guardar(); vm.guardar() }
        regra.waitUntil(5_000) { regra.onAllNodesWithTag("editor").fetchSemanticsNodes().isEmpty() }
        esperarTexto("uma vez")
        regra.waitForIdle()
        regra.onAllNodes(hasText("uma vez")).assertCountEquals(1)
    }

    @Test
    fun guardarDesabilitadoComTextoVazio() {
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.onNodeWithTag("editor").performTextInput("   ")
        regra.onNodeWithText("Guardar").assertIsNotEnabled()
        regra.onNodeWithText("Seu diário começa aqui.").assertExists()
    }

    private fun criar(texto: String, fixada: Boolean = false) = runBlocking {
        val nota = repo.criar(ESPACO_APARELHO, texto)!!
        if (fixada) repo.fixar(ESPACO_APARELHO, nota.id, true)
        agora += 60_000
        nota
    }

    @Test
    fun maisSomeComOEditorAbertoEVoltaAoCancelar() {
        regra.onNodeWithText(FRASE_DO_EDITOR).assertDoesNotExist()
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.onNodeWithText(FRASE_DO_EDITOR).assertIsDisplayed()
        regra.onNodeWithContentDescription("Nova nota").assertDoesNotExist()
        regra.onNodeWithText("Cancelar").performClick()
        regra.onNodeWithContentDescription("Nova nota").assertIsDisplayed()
    }

    @Test
    fun maisMostraOEditorComAListaRolada() {
        repeat(30) { criar("nota $it") }
        esperarTexto("nota 29")
        regra.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("nota 0"))
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.onNodeWithTag("editor").assertIsDisplayed()
        regra.onNodeWithTag("editor").assertIsFocused()
    }

    @Test
    fun cartaoMostraACriacaoMesmoDepoisDeEditar() {
        val nota = criar("primeira")
        runBlocking { repo.editar(ESPACO_APARELHO, nota.id, "mudada") }
        esperarTexto("mudada")
        regra.onNodeWithText("5 de dez. de 2025 às 09:05").assertIsDisplayed()
    }

    @Test
    fun abaFixadasMostraSoAsFixadasComBusca() {
        criar("Ação", fixada = true)
        criar("Feira", fixada = true)
        criar("solta")
        esperarTexto("solta")
        regra.onNodeWithText("Todas").assertDoesNotExist()
        regra.onNodeWithText("Fixadas").performClick()
        regra.onNodeWithText("solta").assertDoesNotExist()
        regra.onNodeWithText("Ação").assertIsDisplayed()
        regra.onNodeWithText("Feira").assertIsDisplayed()
        regra.onAllNodes(hasText("📌 Fixada")).assertCountEquals(2)
        regra.onNodeWithContentDescription("Nova nota").assertDoesNotExist()

        regra.onNodeWithText("Buscar nas notas").performTextInput("acao")
        esperarSumir("Feira")
        regra.onNodeWithText("Ação").assertIsDisplayed()
    }

    @Test
    fun abaFixadasVazia() {
        criar("solta")
        regra.onNodeWithText("Fixadas").performClick()
        esperarTexto("Ainda não há notas fixadas.")
    }

    @Test
    fun editarPelasFixadasAbreOEditorEmNotas() {
        criar("guardada", fixada = true)
        regra.onNodeWithText("Fixadas").performClick()
        esperarTexto("guardada")
        regra.onNodeWithText("Editar").performClick()
        regra.onNodeWithText("Editar nota").assertIsDisplayed()
        regra.onNodeWithText("Suas notas").assertExists()
    }

    @Test
    fun abrirOutraNotaPerguntaAntesDeDescartarOTexto() {
        criar("antiga")
        esperarTexto("antiga")
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.onNodeWithTag("editor").performTextInput("ainda não guardei")
        regra.onNodeWithText("Editar").performClick()
        regra.onNodeWithText(PERGUNTA_DE_DESCARTE).assertIsDisplayed()
        regra.onNodeWithText("Continuar escrevendo").performClick()
        regra.onNodeWithText(PERGUNTA_DE_DESCARTE).assertDoesNotExist()
        regra.runOnIdle { assertEquals("ainda não guardei", vm.editor.value.texto.text) }

        regra.onNodeWithText("Editar").performClick()
        regra.onNodeWithText("Descartar").performClick()
        regra.onNodeWithText(PERGUNTA_DE_DESCARTE).assertDoesNotExist()
        regra.runOnIdle { assertEquals("antiga", vm.editor.value.texto.text) }
    }

    @Test
    fun semMudancaTrocaDeNotaSemPerguntar() {
        val primeira = criar("primeira")
        val segunda = criar("segunda")
        regra.runOnIdle { vm.abrirEditor(primeira); vm.abrirEditor(segunda) }
        regra.onNodeWithText(PERGUNTA_DE_DESCARTE).assertDoesNotExist()
        regra.runOnIdle { assertEquals("segunda", vm.editor.value.texto.text) }
    }

    @Test
    fun pedirAMesmaNotaMantemOQueFoiDigitado() {
        val nota = criar("original")
        regra.runOnIdle {
            vm.abrirEditor(nota)
            vm.digitar(TextFieldValue("original e mais"))
            vm.abrirEditor(nota)
        }
        regra.onNodeWithText(PERGUNTA_DE_DESCARTE).assertDoesNotExist()
        regra.runOnIdle { assertEquals("original e mais", vm.editor.value.texto.text) }
    }
}
