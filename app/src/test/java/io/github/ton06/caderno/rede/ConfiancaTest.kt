package io.github.ton06.caderno.rede

import io.github.ton06.caderno.rede.ServidorFalso.Companion.recurso
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ConfiancaTest {
    private fun servidor() = ServidorFalso(https = true) { 200 to """{"version":"26.11.3"}""" }

    @Test
    fun semCaImportadaRecusa() = servidor().use { s ->
        val erro = assertThrows(ErroDoServidor::class.java) {
            ClienteMemos(s.url, AbrirConexao.https(Confianca.fabrica(null))).versao()
        }
        assertEquals(ErroDoServidor.CertificadoNaoConfiavel, erro)
    }

    @Test
    fun comCaPemConecta() = servidor().use { s ->
        assertEquals("26.11.3", ClienteMemos(s.url, AbrirConexao.https(Confianca.fabrica(recurso("ca.pem")))).versao())
    }

    @Test
    fun comCaDerConecta() = servidor().use { s ->
        assertEquals("26.11.3", ClienteMemos(s.url, AbrirConexao.https(Confianca.fabrica(recurso("ca.der")))).versao())
    }

    @Test
    fun outraCaRecusa() = servidor().use { s ->
        val erro = assertThrows(ErroDoServidor::class.java) {
            ClienteMemos(s.url, AbrirConexao.https(Confianca.fabrica(recurso("outra-ca.pem")))).versao()
        }
        assertEquals(ErroDoServidor.CertificadoNaoConfiavel, erro)
    }

    @Test
    fun arquivoQueNaoECertificado() {
        assertThrows(Confianca.CertificadoInvalido::class.java) { Confianca.ler("não sou um certificado".toByteArray()) }
    }
}
