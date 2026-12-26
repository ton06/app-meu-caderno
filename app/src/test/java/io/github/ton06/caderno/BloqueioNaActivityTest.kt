package io.github.ton06.caderno

import android.app.Activity
import android.app.KeyguardManager
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.WindowManager
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.ton06.caderno.dados.Rascunho
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.ui.NotasViewModel

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowSystemClock
import org.robolectric.shadows.ShadowWindowManagerImpl
import java.io.ByteArrayOutputStream
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class BloqueioNaActivityTest {
    @get:Rule
    val regra = createEmptyComposeRule()

    private lateinit var app: CadernoApp
    private lateinit var controller: ActivityController<MainActivity>

    @Before
    fun preparar() {
        app = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(app)
        app.bloqueio.ligado = false
        app.bloqueio.desativacaoPorAvisar = false
        val keyguard = app.getSystemService(KeyguardManager::class.java)
        shadowOf(keyguard).setIsDeviceSecure(true)
    }

    private fun abrir(): MainActivity {
        controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        return controller.get()
    }

    private fun esperarTexto(texto: String) =
        regra.waitUntil(5_000) { regra.onAllNodes(hasText(texto)).fetchSemanticsNodes().isNotEmpty() }

    private fun esperarSumir(texto: String) =
        regra.waitUntil(5_000) { regra.onAllNodes(hasText(texto)).fetchSemanticsNodes().isEmpty() }

    private fun esperarPerfilRenderizar() =
        regra.waitUntil(5_000) { regra.onAllNodes(hasText("Só no aparelho")).fetchSemanticsNodes().isNotEmpty() }

    /** Espera a Activity pedir uma confirmação e devolve o Intent que a abriu. */
    private fun esperarPedido(activity: MainActivity): Intent {
        regra.waitUntil(5_000) { shadowOf(activity).peekNextStartedActivityForResult() != null }
        return shadowOf(activity).nextStartedActivityForResult.intent
    }

    private fun responder(
        activity: MainActivity,
        intent: Intent,
        resultado: Int = Activity.RESULT_OK,
        dados: Intent? = null,
    ) {
        regra.runOnUiThread { shadowOf(activity).receiveResult(intent, resultado, dados) }
    }

    @Test
    fun abreBloqueadaEPedeConfirmacaoUmaVez() {
        app.bloqueio.ligado = true
        runBlocking { app.notas.criar(ESPACO_APARELHO, "segredo") }
        val activity = abrir()
        esperarTexto("O diário está bloqueado.")
        regra.onNodeWithText("segredo").assertDoesNotExist()
        val pedido = esperarPedido(activity)
        assertNotNull(pedido)
        regra.waitForIdle()
        assertNull(shadowOf(activity).peekNextStartedActivityForResult())
    }

    @Test
    fun respostaPositivaDesbloqueia() {
        app.bloqueio.ligado = true
        runBlocking { app.notas.criar(ESPACO_APARELHO, "segredo") }
        val activity = abrir()
        esperarTexto("O diário está bloqueado.")
        val pedido = esperarPedido(activity)
        responder(activity, pedido)
        esperarTexto("segredo")
        regra.onNodeWithText("O diário está bloqueado.").assertDoesNotExist()
    }

    @Test
    fun recriarDesbloqueadoNaoBloqueiaNemPedeDeNovo() {
        app.bloqueio.ligado = true
        runBlocking { app.notas.criar(ESPACO_APARELHO, "segredo") }
        val activity = abrir()
        esperarTexto("O diário está bloqueado.")
        responder(activity, esperarPedido(activity))
        esperarTexto("segredo")
        controller.recreate()
        regra.waitForIdle()
        esperarTexto("segredo")
        regra.onNodeWithText("O diário está bloqueado.").assertDoesNotExist()
        assertNull(shadowOf(controller.get()).peekNextStartedActivityForResult())
    }

    @Test
    fun girarBloqueadoNaoPedeDeNovo() {
        app.bloqueio.ligado = true
        val activity = abrir()
        esperarTexto("O diário está bloqueado.")
        val pedido = esperarPedido(activity)
        responder(activity, pedido, Activity.RESULT_CANCELED)
        regra.waitForIdle()
        assertNull(shadowOf(activity).peekNextStartedActivityForResult())
        controller.recreate()
        regra.waitForIdle()
        esperarTexto("O diário está bloqueado.")
        assertNull(shadowOf(controller.get()).peekNextStartedActivityForResult())
    }

    @Test
    fun voltarNaTelaBloqueadaSaiDoApp() {
        app.bloqueio.ligado = true
        val activity = abrir()
        esperarTexto("O diário está bloqueado.")
        regra.runOnUiThread { activity.onBackPressedDispatcher.onBackPressed() }
        regra.waitForIdle()
        assertTrue(activity.isFinishing)
    }

    @Test
    fun flagSecureAcompanhaAOpcaoEIncluiDialogo() {
        runBlocking { app.notas.criar(ESPACO_APARELHO, "nota com conteúdo") }
        val activity = abrir()
        esperarTexto("nota com conteúdo")
        val janela = activity.window
        assertEquals(0, janela.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE)

        regra.onNodeWithText("Perfil").performClick()
        // TelaPerfil não desenha enquanto vm.todas não carrega; espera o Perfil renderizar.
        esperarPerfilRenderizar()
        regra.onNodeWithContentDescription("Bloqueio do app").performClick()
        responder(activity, esperarPedido(activity))
        regra.waitUntil(5_000) { janela.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0 }

        regra.onNodeWithText("Notas").performClick()
        regra.onNodeWithText("Excluir").performClick()
        regra.onNodeWithText("Excluir esta nota? Esta ação não pode ser desfeita.").assertIsDisplayed()
        regra.waitForIdle()
        val dialogo = ShadowDialog.getLatestDialog()
        assertNotNull(dialogo)
        assertTrue(dialogo.window!!.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
        regra.onNodeWithText("Cancelar").performClick()

        regra.onNodeWithText("Perfil").performClick()
        esperarPerfilRenderizar()
        regra.onNodeWithContentDescription("Bloqueio do app").performClick()
        responder(activity, esperarPedido(activity))
        regra.waitUntil(5_000) { janela.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE == 0 }
    }

    @Test
    fun menuDaFotoRecebeFlagSecureComOBloqueioLigadoENaoSemEle() {
        val activity = abrir()
        regra.onNodeWithText("Perfil").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasContentDescription("Escolher foto de perfil")).fetchSemanticsNodes().isNotEmpty()
        }
        val png = ByteArrayOutputStream().also {
            Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it)
        }.toByteArray()
        val uri = Uri.parse("content://fotos/1")
        val conteudo = app.contentResolver
        shadowOf(conteudo).registerInputStream(uri, png.inputStream())

        regra.onNodeWithContentDescription("Bloqueio do app").performClick()
        responder(activity, esperarPedido(activity))
        regra.waitUntil(5_000) { activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0 }
        regra.onNodeWithContentDescription("Escolher foto de perfil").performClick()
        responder(activity, esperarPedido(activity), Activity.RESULT_OK, Intent().setData(uri))
        controller.resume()
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasContentDescription("Foto de perfil: trocar ou remover")).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithContentDescription("Foto de perfil: trocar ou remover").performClick()
        regra.onNodeWithText("Remover foto").assertIsDisplayed()
        regra.waitForIdle()
        assertTrue(janelaDoMenu(activity).flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
    }

    @Test
    fun menuDaFotoNaoRecebeFlagSecureComOBloqueioDesligado() {
        val activity = abrir()
        regra.onNodeWithText("Perfil").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasContentDescription("Escolher foto de perfil")).fetchSemanticsNodes().isNotEmpty()
        }
        val png = ByteArrayOutputStream().also {
            Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it)
        }.toByteArray()
        val uri = Uri.parse("content://fotos/1")
        val conteudo = app.contentResolver
        shadowOf(conteudo).registerInputStream(uri, png.inputStream())

        regra.onNodeWithContentDescription("Escolher foto de perfil").performClick()
        responder(activity, esperarPedido(activity), Activity.RESULT_OK, Intent().setData(uri))
        controller.resume()
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasContentDescription("Foto de perfil: trocar ou remover")).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithContentDescription("Foto de perfil: trocar ou remover").performClick()
        regra.onNodeWithText("Remover foto").assertIsDisplayed()
        regra.waitForIdle()
        assertTrue(janelaDoMenu(activity).flags and WindowManager.LayoutParams.FLAG_SECURE == 0)
    }

    /** Os parâmetros da janela do menu suspenso, que o Compose não expõe pela interface pública. */
    private fun janelaDoMenu(activity: MainActivity): WindowManager.LayoutParams {
        val views = (shadowOf(activity.windowManager) as ShadowWindowManagerImpl).views
        assertTrue("esperava a janela do menu além da raiz: $views", views.size > 1)
        val popup = views.last()
        return popup.javaClass.getMethod("getParams\$androidx_compose_ui_ui").invoke(popup) as WindowManager.LayoutParams
    }

    @Test
    fun fotoEscolhidaDepoisDeTrintaSegundosEUsada() {
        app.bloqueio.ligado = true
        val activity = abrir()
        esperarTexto("O diário está bloqueado.")
        responder(activity, esperarPedido(activity))
        esperarSumir("O diário está bloqueado.")
        regra.onNodeWithText("Perfil").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasContentDescription("Escolher foto de perfil")).fetchSemanticsNodes().isNotEmpty()
        }

        val png = ByteArrayOutputStream().also {
            Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it)
        }.toByteArray()
        val uri = Uri.parse("content://fotos/1")
        val conteudo = app.contentResolver
        shadowOf(conteudo).registerInputStream(uri, png.inputStream())

        regra.onNodeWithContentDescription("Escolher foto de perfil").performClick()
        val escolha = esperarPedido(activity)
        // O seletor do sistema cobre o app por mais de 30 segundos.
        controller.pause().stop()
        ShadowSystemClock.advanceBy(Duration.ofSeconds(30))
        controller.start()
        responder(activity, escolha, Activity.RESULT_OK, Intent().setData(uri))
        controller.resume()
        esperarTexto("O diário está bloqueado.")
        regra.onNodeWithContentDescription("Foto de perfil: trocar ou remover").assertDoesNotExist()

        responder(activity, esperarPedido(activity))
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasContentDescription("Foto de perfil: trocar ou remover")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun rascunhoEmEdicaoNaoApareceAntesDoDesbloqueioEDepoisEstaNoEditor() {
        app.bloqueio.ligado = true
        val activity = abrir()
        esperarTexto("O diário está bloqueado.")
        responder(activity, esperarPedido(activity))
        esperarSumir("O diário está bloqueado.")

        val vm = ViewModelProvider(activity)[NotasViewModel::class.java]
        regra.waitUntil(5_000) { !vm.editor.value.restaurando }
        vm.abrirEditor()
        vm.digitar(TextFieldValue("texto em edição"))

        // O app é encerrado e reaberto com ViewModels novos sobre o mesmo banco.
        controller.pause().stop()
        controller.destroy()
        val nova = abrir()
        esperarTexto("O diário está bloqueado.")
        regra.waitForIdle()
        regra.onNodeWithText("texto em edição").assertDoesNotExist()
        regra.onNodeWithText("Nova nota").assertDoesNotExist()

        responder(nova, esperarPedido(nova))
        esperarSumir("O diário está bloqueado.")
        esperarTexto("texto em edição")
    }

    @Test
    fun avisoDeNotaOriginalExcluidaSoApareceDepoisDoDesbloqueio() {
        app.bloqueio.ligado = true
        val nota = runBlocking { app.notas.criar(ESPACO_APARELHO, "a")!! }
        runBlocking {
            app.notas.preservar(ESPACO_APARELHO, Rascunho("a b", nota))
            app.banco.notas().apagar(ESPACO_APARELHO, nota.id)
        }
        val activity = abrir()
        esperarTexto("O diário está bloqueado.")
        regra.waitForIdle()
        regra.onNodeWithText("a b").assertDoesNotExist()
        regra.onNodeWithText("A nota original foi excluída; o texto voltou como nota nova.").assertDoesNotExist()

        responder(activity, esperarPedido(activity))
        esperarSumir("O diário está bloqueado.")
        esperarTexto("a b")
        esperarTexto("A nota original foi excluída; o texto voltou como nota nova.")
    }
}
