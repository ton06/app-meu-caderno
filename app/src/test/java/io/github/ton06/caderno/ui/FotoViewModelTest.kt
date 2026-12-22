package io.github.ton06.caderno.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ExifInterface
import io.github.ton06.caderno.dados.FotoDePerfil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FotoViewModelTest {
    @get:Rule
    val pasta = TemporaryFolder()

    @Before
    fun principal() = Dispatchers.setMain(Dispatchers.Unconfined)

    @After
    fun soltar() = Dispatchers.resetMain()

    private fun vm() = FotoViewModel(FotoDePerfil(File(pasta.root, "perfil")), Dispatchers.Unconfined)

    private suspend fun FotoViewModel.proximaMensagem() = withTimeout(5_000) { mensagens.first() }

    /** Metade esquerda vermelha e direita azul, com a posição e a localização pedidas. */
    private fun jpeg(largura: Int, altura: Int, posicao: Int = ExifInterface.ORIENTATION_NORMAL): ByteArray {
        val b = Bitmap.createBitmap(largura, altura, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        c.drawColor(Color.BLUE)
        c.drawRect(0f, 0f, largura / 2f, altura.toFloat(), Paint().apply { color = Color.RED })
        val arquivo = pasta.newFile()
        arquivo.outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        ExifInterface(arquivo.path).apply {
            setAttribute(ExifInterface.TAG_ORIENTATION, "$posicao")
            setAttribute(ExifInterface.TAG_GPS_LATITUDE, "23/1,33/1,0/1")
            setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, "S")
            setAttribute(ExifInterface.TAG_GPS_LONGITUDE, "46/1,38/1,0/1")
            setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, "W")
            saveAttributes()
        }
        return arquivo.readBytes()
    }

    private fun imagem(bytes: ByteArray?): Bitmap = BitmapFactory.decodeByteArray(bytes!!, 0, bytes.size)

    @Test
    fun guardaReduzidaEContinuaDepoisDeReabrir() {
        val vm = vm()
        assertNull(vm.foto.value)
        vm.escolher { ByteArrayInputStream(jpeg(4000, 2000)) }
        val guardada = imagem(vm.foto.value)
        assertTrue("${guardada.width}", guardada.width in 512..1023)
        assertEquals(guardada.width, guardada.height * 2)
        assertArrayEquals(vm.foto.value, vm().foto.value)
    }

    @Test
    fun fotoDeLadoFicaEmPeESemLocalizacao() {
        val original = jpeg(1200, 800, ExifInterface.ORIENTATION_ROTATE_90)
        assertTrue(ExifInterface(ByteArrayInputStream(original)).getLatLong(FloatArray(2)))
        val vm = vm()
        vm.escolher { ByteArrayInputStream(original) }
        val guardada = imagem(vm.foto.value)
        assertTrue("em pé", guardada.height > guardada.width)
        // Girada no sentido horário, a metade esquerda vira a de cima.
        val cima = guardada.getPixel(guardada.width / 2, 20)
        val baixo = guardada.getPixel(guardada.width / 2, guardada.height - 20)
        assertTrue(Color.red(cima) > 200 && Color.blue(cima) < 60)
        assertTrue(Color.blue(baixo) > 200 && Color.red(baixo) < 60)
        assertFalse(ExifInterface(ByteArrayInputStream(vm.foto.value)).getLatLong(FloatArray(2)))
    }

    @Test
    fun fotoEspelhadaEDesfeita() {
        val vm = vm()
        vm.escolher { ByteArrayInputStream(jpeg(800, 600, ExifInterface.ORIENTATION_FLIP_HORIZONTAL)) }
        val guardada = imagem(vm.foto.value)
        assertTrue(Color.blue(guardada.getPixel(20, 100)) > 200)
        assertTrue(Color.red(guardada.getPixel(guardada.width - 20, 100)) > 200)
    }

    @Test
    fun arquivoInvalidoMantemAFotoAnterior() = runBlocking {
        val vm = vm()
        vm.escolher { ByteArrayInputStream(jpeg(600, 600)) }
        val anterior = vm.foto.value
        assertNotNull(anterior)
        vm.escolher { ByteArrayInputStream("não é imagem".toByteArray()) }
        assertEquals("Não foi possível usar esta imagem.", vm.proximaMensagem())
        vm.escolher { null }
        assertEquals("Não foi possível usar esta imagem.", vm.proximaMensagem())
        assertArrayEquals(anterior, vm.foto.value)
        assertArrayEquals(anterior, vm().foto.value)
    }

    @Test
    fun acimaDe30MbERecusada() = runBlocking {
        val vm = vm()
        vm.escolher {
            object : InputStream() {
                override fun read() = 0
                override fun read(b: ByteArray, off: Int, len: Int) = len
            }
        }
        assertEquals("A foto pode ter no máximo 30 MB.", vm.proximaMensagem())
        assertNull(vm.foto.value)
    }

    @Test
    fun removerApagaDoAparelho() {
        val vm = vm()
        vm.escolher { ByteArrayInputStream(jpeg(600, 600)) }
        vm.remover()
        assertNull(vm.foto.value)
        assertNull(vm().foto.value)
        assertEquals(emptyList<File>(), File(pasta.root, "perfil").listFiles().orEmpty().toList())
    }
}
