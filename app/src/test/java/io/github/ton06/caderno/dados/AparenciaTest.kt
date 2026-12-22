package io.github.ton06.caderno.dados

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dominio.Alvo
import io.github.ton06.caderno.dominio.Tema
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AparenciaTest {
    @get:Rule
    val pasta = TemporaryFolder()

    private val prefs = ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("aparencia-teste", Context.MODE_PRIVATE)
    private val id = "0123456789abcdef0123456789abcdef.png"
    private val outro = "fedcba9876543210fedcba9876543210.jpg"

    @Test
    fun temaEPapelSobrevivemAReabrir() {
        PreferenciasDeAparencia(prefs).apply {
            assertEquals(Tema.SISTEMA, tema)
            assertFalse(papelDeCarta)
            tema = Tema.ESCURO
            papelDeCarta = true
        }
        val reaberta = PreferenciasDeAparencia(prefs)
        assertEquals(Tema.ESCURO, reaberta.tema)
        assertTrue(reaberta.papelDeCarta)
    }

    @Test
    fun fundoPorEspacoEAlvo() {
        val p = PreferenciasDeAparencia(prefs)
        p.escolherFundo("servidor:a", Alvo.PAGINA, id)
        assertEquals(id, p.fundo("servidor:a", Alvo.PAGINA))
        assertNull(p.fundo("servidor:a", Alvo.EDITOR))
        assertNull(p.fundo("servidor:b", Alvo.PAGINA))
        p.escolherFundo("servidor:a", Alvo.PAGINA, null)
        assertNull(p.fundo("servidor:a", Alvo.PAGINA))
    }

    @Test
    fun cacheGuardaLeEApagaAsQueSairam() {
        val cache = CacheDeFundos(pasta.root)
        cache.guardar("servidor:a", id, byteArrayOf(1, 2))
        cache.guardar("servidor:a", outro, byteArrayOf(3))
        assertArrayEquals(byteArrayOf(1, 2), cache.ler("servidor:a", id))
        assertNull(cache.ler("servidor:b", id))
        cache.manterSo("servidor:a", setOf(id))
        assertNull(cache.ler("servidor:a", outro))
        assertArrayEquals(byteArrayOf(1, 2), cache.ler("servidor:a", id))
    }

    @Test
    fun cacheRecusaNomeQueSaiDaPasta() {
        assertThrows(IllegalArgumentException::class.java) { CacheDeFundos(pasta.root).guardar("servidor:a", "../fora", byteArrayOf(1)) }
    }
}
