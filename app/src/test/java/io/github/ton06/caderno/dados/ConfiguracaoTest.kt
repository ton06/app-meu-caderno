package io.github.ton06.caderno.dados

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Servidor
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Cifra de mentira, mas reversível e visível: o teste confere que nada vai em claro. */
class CofreDeTeste : Cofre {
    override fun cifrar(claro: ByteArray) = claro.reversedArray().map { (it.toInt() xor 0x5a).toByte() }.toByteArray()
    override fun decifrar(cifrado: ByteArray) = cifrado.map { (it.toInt() xor 0x5a).toByte() }.toByteArray().reversedArray()
}

@RunWith(RobolectricTestRunner::class)
class ConfiguracaoTest {
    private val prefs = ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("teste", Context.MODE_PRIVATE)
    private val servidor = Servidor("https://notas.exemplo", "ana", temCa = false)

    private fun nova() = Configuracao(prefs, CofreDeTeste())

    @Test
    fun comecaNoAparelho() {
        assertEquals(ESPACO_APARELHO, nova().espacoAtivo.value)
        assertNull(nova().servidorAtivo())
    }

    @Test
    fun conectarAtivaOEspacoESobreviveAReabrir() {
        nova().conectar(servidor, "memos_pat_segredo", "CA".toByteArray())
        val reaberta = nova()
        assertEquals(servidor.espaco, reaberta.espacoAtivo.value)
        assertEquals(servidor.copy(temCa = true), reaberta.servidorAtivo())
        assertEquals("memos_pat_segredo", reaberta.token(servidor.espaco))
        assertArrayEquals("CA".toByteArray(), reaberta.ca(servidor.espaco))
    }

    @Test
    fun segredosNuncaEmClaroNoDisco() {
        nova().conectar(servidor, "memos_pat_segredo", "-----BEGIN CERTIFICATE-----".toByteArray())
        val tudo = prefs.all.values.joinToString(" ")
        assertFalse(tudo.contains("memos_pat_segredo"))
        assertFalse(tudo.contains("BEGIN CERTIFICATE"))
    }

    @Test
    fun sairApagaCredencialEVoltaAoAparelho() {
        val config = nova()
        config.conectar(servidor, "memos_pat_segredo", null)
        config.sair(servidor.espaco)
        assertEquals(ESPACO_APARELHO, config.espacoAtivo.value)
        assertNull(config.token(servidor.espaco))
        assertEquals(emptyList<Servidor>(), nova().servidores.value)
    }

    @Test
    fun alternarEntreAparelhoEServidor() {
        val config = nova()
        config.conectar(servidor, "t", null)
        config.ativar(ESPACO_APARELHO)
        assertEquals(ESPACO_APARELHO, nova().espacoAtivo.value)
        config.ativar(servidor.espaco)
        assertEquals(servidor.espaco, nova().espacoAtivo.value)
        config.ativar("servidor:desconhecido")
        assertEquals(servidor.espaco, config.espacoAtivo.value)
    }
}
