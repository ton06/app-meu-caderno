package io.github.ton06.caderno.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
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
class TelaCalendarioTest {
    @get:Rule
    val regra = createComposeRule()

    private val zona = ZoneId.systemDefault()
    private fun ms(dia: Int) = ZonedDateTime.of(2026, 12, dia, 12, 0, 0, 0, zona).toInstant().toEpochMilli()
    private lateinit var banco: BancoCaderno

    @Before
    fun abrir() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        var quando = ms(5)
        val repo = RepositorioDeNotas(banco.notas(), relogio = { quando })
        runBlocking {
            repo.criar(ESPACO_APARELHO, "mercado")
            repo.criar(ESPACO_APARELHO, "padaria")
            quando = ms(9)
            repo.criar(ESPACO_APARELHO, "outro dia")
        }
        val vm = NotasViewModel(repo, MutableStateFlow(ESPACO_APARELHO))
        val relogio = { ms(22) }
        regra.setContent { TemaCaderno(Tema.CLARO) { TelaPrincipal(vm, relogio = relogio, calendario = EstadoDoCalendario(relogio)) } }
        regra.waitUntil(5_000) { !vm.editor.value.restaurando }
        regra.onNodeWithText("Calendário").performClick()
    }

    @After
    fun fechar() = banco.close()

    @Test
    fun diaComDuasNotas() {
        regra.onNodeWithText("Dezembro de 2026").assertIsDisplayed()
        regra.onNodeWithText("Nenhuma nota neste dia.").assertIsDisplayed()
        regra.onNodeWithTag("dia-2026-12-05").performClick()
        regra.onNodeWithText("2 notas").assertIsDisplayed()
        regra.onNodeWithText("mercado").assertExists()
        regra.onNodeWithText("padaria").assertExists()
    }

    @Test
    fun proximoMesSelecionaODia1() {
        regra.onNodeWithContentDescription("Próximo mês").performClick()
        regra.onNodeWithText("Janeiro de 2027").assertIsDisplayed()
        regra.onNodeWithText("sexta-feira, 1 de janeiro").assertIsDisplayed()
        regra.onNodeWithText("Hoje").performClick()
        regra.onNodeWithText("terça-feira, 22 de dezembro").assertIsDisplayed()
    }

    @Test
    fun editarPeloCalendarioAbreOEditorEmNotas() {
        regra.onNodeWithTag("dia-2026-12-09").performClick()
        regra.onNodeWithText("Editar").performClick()
        regra.onNodeWithText("Editar nota").assertIsDisplayed()
    }
}
