package io.github.ton06.caderno.ui

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.CofreDeTeste
import io.github.ton06.caderno.dados.Configuracao
import io.github.ton06.caderno.dados.FotoDePerfil
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Servidor
import io.github.ton06.caderno.dominio.Tema
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class BotaoDaContaTest {
    @get:Rule
    val regra = createComposeRule()

    @get:Rule
    val pasta = TemporaryFolder()

    private lateinit var banco: BancoCaderno
    private lateinit var config: Configuracao
    private lateinit var foto: FotoViewModel

    @Before
    fun abrir() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        banco = Room.inMemoryDatabaseBuilder(contexto, BancoCaderno::class.java).allowMainThreadQueries().build()
        config = Configuracao(contexto.getSharedPreferences("conta", Context.MODE_PRIVATE), CofreDeTeste())
        config.conectar(Servidor("https://exemplo.org", "ana", temCa = false), "token", null)
        foto = FotoViewModel(FotoDePerfil(pasta.root))
        val vm = NotasViewModel(RepositorioDeNotas(banco.notas()), config.espacoAtivo)
        val servidor = ServidorViewModel(config, { _, _ -> error("sem rede") })
        regra.setContent { TemaCaderno(Tema.CLARO) { TelaPrincipal(vm, servidor, foto = foto) } }
        regra.waitUntil(5_000) { !vm.editor.value.restaurando }
    }

    @After
    fun fechar() = banco.close()

    @Test
    fun fotoTomaOLugarDaInicialSoComServidor() {
        regra.onNodeWithText("A", useUnmergedTree = true).assertExists()
        val png = ByteArrayOutputStream().also {
            Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it)
        }.toByteArray()
        foto.escolher { png.inputStream() }
        regra.waitUntil(5_000) { regra.onAllNodes(hasText("A"), useUnmergedTree = true).fetchSemanticsNodes().isEmpty() }
        regra.onNodeWithContentDescription("Servidor e conta").assertExists()

        regra.runOnIdle { config.ativar(ESPACO_APARELHO) }
        regra.onNodeWithText("Aparelho", useUnmergedTree = true).assertExists()
    }
}
