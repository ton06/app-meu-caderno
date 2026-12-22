package io.github.ton06.caderno.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.foundation.layout.PaddingValues
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.CacheDeFundos
import io.github.ton06.caderno.dados.PreferenciasDeAparencia
import io.github.ton06.caderno.dominio.Tema
import io.github.ton06.caderno.rede.ApiDeFundos
import io.github.ton06.caderno.rede.Fundo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class TelaAparenciaTest {
    @get:Rule
    val regra = createComposeRule()

    @get:Rule
    val pasta = TemporaryFolder()

    private val prefs = PreferenciasDeAparencia(
        ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("aparencia-tela", Context.MODE_PRIVATE),
    )

    /** O Memos sem a galeria: a saúde responde, mas não é a galeria (A4). */
    private val semGaleria = object : ApiDeFundos {
        override fun disponivel() = false
        override fun listar() = emptyList<Fundo>()
        override fun baixar(id: String) = ByteArray(0)
        override fun enviar(nome: String, imagem: ByteArray) = error("não envia")
        override fun excluir(id: String) = Unit
    }

    private fun abrir(): AparenciaViewModel {
        val vm = AparenciaViewModel(prefs, CacheDeFundos(pasta.root), MutableStateFlow("servidor:a"), { semGaleria }, Dispatchers.Unconfined)
        regra.setContent { TemaCaderno(escuro = false) { TelaAparencia(vm, PaddingValues()) } }
        return vm
    }

    @Test
    fun escolherEscuroEPapelDeCarta() {
        val vm = abrir()
        regra.onNodeWithText("Escuro").performClick()
        regra.onNodeWithContentDescription("Papel de carta").performClick()
        assertEquals(Tema.ESCURO, vm.estado.value.tema)
        assertEquals(Tema.ESCURO, prefs.tema)
        assertTrue(prefs.papelDeCarta)
    }

    @Test
    fun servidorSemGaleriaExplica() {
        abrir()
        regra.waitUntil(5_000) {
            regra.onAllNodes(androidx.compose.ui.test.hasText("Este servidor não oferece planos de fundo.")).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithText("Este servidor não oferece planos de fundo.").assertIsDisplayed()
    }
}
