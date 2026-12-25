package io.github.ton06.caderno.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.AppInfo
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.PreferenciaDeBloqueio
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class TelaBloqueadaTest {
    @get:Rule
    val regra = createComposeRule()

    private val prefs = PreferenciaDeBloqueio(
        ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("bloqueio-tela", Context.MODE_PRIVATE),
    )
    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private lateinit var vm: NotasViewModel
    private lateinit var bloqueio: BloqueioViewModel
    private val pedidos = mutableListOf<Pedido>()
    private var relogio = 100_000L

    private fun agora(): Long =
        ZonedDateTime.of(2026, 12, 5, 12, 0, 0, 0, ZoneId.systemDefault()).toInstant().toEpochMilli() + (relogio - 100_000L)

    @Before
    fun preparar() {
        prefs.ligado = true
        prefs.desativacaoPorAvisar = false
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas(), relogio = { agora() })
        runBlocking {
            repo.criar(ESPACO_APARELHO, "segredo da pessoa")
            repo.criar(ESPACO_APARELHO, "outra nota")
        }
    }

    @After
    fun fechar() = banco.close()

    private fun abrirPrincipal() {
        vm = NotasViewModel(repo, MutableStateFlow(ESPACO_APARELHO))
        bloqueio = BloqueioViewModel(prefs, { true }, relogio = { relogio })
        val calendario = EstadoDoCalendario(relogio = { agora() })
        regra.setContent {
            TemaCaderno(Tema.CLARO) {
                ComBloqueio(bloqueio, aoPedir = { pedido ->
                    if (bloqueio.pedir(pedido)) pedidos += pedido
                }) {
                    TelaPrincipal(vm, relogio = { agora() }, calendario = calendario)
                }
            }
        }
    }

    private fun esperarTexto(texto: String) =
        regra.waitUntil(5_000) { regra.onAllNodes(hasText(texto)).fetchSemanticsNodes().isNotEmpty() }

    private fun desbloquear() {
        regra.runOnUiThread { bloqueio.responder(true) }
    }

    private fun bloquearDeNovo() {
        regra.runOnUiThread {
            bloqueio.aoSair()
            relogio += 30_000
            bloqueio.aoEntrar()
        }
    }

    @Test
    fun bloqueadoSoExisteONomeOTextoEOBotao() {
        abrirPrincipal()
        regra.waitForIdle()
        regra.onNodeWithText(AppInfo.NOME).assertIsDisplayed()
        regra.onNodeWithText("O diário está bloqueado.").assertIsDisplayed()
        regra.onNodeWithText("Desbloquear").assertIsDisplayed()
        regra.onNodeWithText("segredo da pessoa").assertDoesNotExist()
        regra.onNodeWithText("Buscar nas notas").assertDoesNotExist()
        regra.onNodeWithContentDescription("Nova nota").assertDoesNotExist()
        regra.onNodeWithText("Notas").assertDoesNotExist()
        // A confirmação abriu sozinha uma vez; o botão pede de novo.
        assertEquals(listOf(Pedido.DESBLOQUEAR), pedidos)
        regra.onNodeWithText("Desbloquear").performClick()
        assertEquals(listOf(Pedido.DESBLOQUEAR, Pedido.DESBLOQUEAR), pedidos)
    }

    @Test
    fun atalhosDeTecladoNaoAgemBloqueado() {
        abrirPrincipal()
        regra.onNodeWithText("Desbloquear").performClick()
        regra.onNodeWithText("Desbloquear").performSemanticsAction(SemanticsActions.RequestFocus)
        regra.onNodeWithText("Desbloquear").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.N) } }
        regra.runOnIdle { assertFalse(vm.editor.value.aberto) }
        regra.onNodeWithTag("raiz").assertDoesNotExist()
        desbloquear()
        esperarTexto("segredo da pessoa")
        regra.onNodeWithTag("raiz").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.N) } }
        regra.runOnIdle { assertEquals(true, vm.editor.value.aberto) }
    }

    @Test
    fun atalhoDeBuscaNaoAgeBloqueado() {
        abrirPrincipal()
        regra.onNodeWithText("Desbloquear").performClick()
        regra.onNodeWithText("Desbloquear").performSemanticsAction(SemanticsActions.RequestFocus)
        regra.onNodeWithText("Desbloquear").performKeyInput { pressKey(Key.Slash) }
        regra.onNodeWithText("Buscar nas notas").assertDoesNotExist()
        desbloquear()
        esperarTexto("segredo da pessoa")
        regra.onNodeWithText("Buscar nas notas").assertIsNotFocused()
        regra.onNodeWithTag("raiz").performKeyInput { pressKey(Key.Slash) }
        regra.onNodeWithText("Buscar nas notas").assertIsFocused()
    }

    @Test
    fun dialogoDeExclusaoSomeSemExcluir() {
        abrirPrincipal()
        desbloquear()
        esperarTexto("segredo da pessoa")
        regra.onAllNodesWithText("Excluir")[0].performClick()
        regra.onNodeWithText("Excluir esta nota? Esta ação não pode ser desfeita.").assertIsDisplayed()
        bloquearDeNovo()
        regra.onNodeWithText("Excluir esta nota? Esta ação não pode ser desfeita.").assertDoesNotExist()
        regra.onNodeWithText("segredo da pessoa").assertDoesNotExist()
        desbloquear()
        esperarTexto("segredo da pessoa")
        esperarTexto("outra nota")
        assertEquals(2, runBlocking { repo.notas(ESPACO_APARELHO).first().size })
    }

    @Test
    fun desbloqueadoVoltaAMesmaAbaOMesmoMesEOTextoDoEditor() {
        abrirPrincipal()
        desbloquear()
        esperarTexto("segredo da pessoa")
        regra.onNodeWithText("Calendário").performClick()
        regra.onNodeWithText("Dezembro de 2026").assertIsDisplayed()
        regra.onNodeWithContentDescription("Próximo mês").performClick()
        regra.onNodeWithText("Janeiro de 2027").assertIsDisplayed()
        regra.onNodeWithText("Notas").performClick()
        regra.onNodeWithContentDescription("Nova nota").performClick()
        regra.onNodeWithTag("editor").performTextInput("texto em edição")
        bloquearDeNovo()
        regra.onNodeWithText("texto em edição").assertDoesNotExist()
        desbloquear()
        esperarTexto("texto em edição")
        regra.onNodeWithText("Calendário").performClick()
        regra.onNodeWithText("Janeiro de 2027").assertIsDisplayed()
    }

    @Test
    fun avisoDeBloqueioDesativadoApareceEFecha() {
        val avisoPrefs = PreferenciaDeBloqueio(
            ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("bloqueio-aviso", Context.MODE_PRIVATE),
        )
        avisoPrefs.ligado = true
        avisoPrefs.desativacaoPorAvisar = false
        val desativado = BloqueioViewModel(avisoPrefs, { false })
        regra.setContent {
            TemaCaderno(Tema.CLARO) {
                ComBloqueio(desativado, aoPedir = {}) {
                    Text("conteudo liberado")
                }
            }
        }
        val texto = "O bloqueio do app foi desativado porque o aparelho não tem mais desenho, PIN nem senha. Suas notas continuam aqui."
        regra.onNodeWithText(texto).assertIsDisplayed()
        regra.onNodeWithText("conteudo liberado").assertIsDisplayed()
        regra.onNodeWithText("Entendi").performClick()
        regra.onNodeWithText(texto).assertDoesNotExist()
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = null), desativado.estado.value)
    }

    @Test
    fun avisoSemBloqueioDeTelaApareceEFecha() {
        val semPrefs = PreferenciaDeBloqueio(
            ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("bloqueio-sem", Context.MODE_PRIVATE),
        )
        semPrefs.ligado = false
        semPrefs.desativacaoPorAvisar = false
        val semTela = BloqueioViewModel(semPrefs, { false })
        regra.setContent {
            TemaCaderno(Tema.CLARO) {
                ComBloqueio(semTela, aoPedir = {}) {
                    Column {
                        Button(onClick = { semTela.pedir(Pedido.LIGAR) }) { Text("Ligar") }
                    }
                }
            }
        }
        regra.onNodeWithText("Ligar").performClick()
        val texto = "Para usar o bloqueio, configure antes um desenho, PIN ou senha nas configurações de segurança do aparelho."
        regra.onNodeWithText(texto).assertIsDisplayed()
        regra.onNodeWithText("Entendi").performClick()
        regra.onNodeWithText(texto).assertDoesNotExist()
        assertFalse(semPrefs.ligado)
    }
}
