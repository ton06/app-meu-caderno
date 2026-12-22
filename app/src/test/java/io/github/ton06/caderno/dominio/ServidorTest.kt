package io.github.ton06.caderno.dominio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ServidorTest {
    @Test
    fun enderecoHttpsNormalizado() {
        assertEquals(Endereco.Valido("https://notas.exemplo"), Endereco.validar("  https://notas.exemplo/ "))
        assertEquals(Endereco.Valido("https://exemplo:8443/memos"), Endereco.validar("https://exemplo:8443/memos//"))
    }

    @Test
    fun recusaHttpEInvalidos() {
        assertEquals(Endereco.Invalido("Use um endereço https://."), Endereco.validar("http://exemplo"))
        assertEquals(Endereco.Invalido("Use um endereço https://."), Endereco.validar("exemplo.com"))
        assertEquals(Endereco.Invalido("Endereço inválido."), Endereco.validar("https://"))
        assertEquals(Endereco.Invalido("Endereço inválido."), Endereco.validar("https://a b"))
        assertEquals(Endereco.Invalido("Use o endereço sem usuário, consulta ou fragmento."), Endereco.validar("https://u:s@exemplo"))
        assertEquals(Endereco.Invalido("Use o endereço sem usuário, consulta ou fragmento."), Endereco.validar("https://exemplo/?a=1"))
    }

    @Test
    fun versaoCompativel() {
        assertTrue(Versao.compativel("26.11.3"))
        assertTrue(Versao.compativel("26.11.0"))
        assertFalse(Versao.compativel("26.10.9"))
        assertFalse(Versao.compativel("26.110.0"))
        assertFalse(Versao.compativel(""))
    }

    @Test
    fun espacoDependeDoEnderecoEDoUsuario() {
        val a = Servidor.espacoDe("https://a", "ana")
        assertTrue(a.startsWith("servidor:"))
        assertEquals(a.length, "servidor:".length + 16)
        assertEquals(a, Servidor.espacoDe("https://a", "ana"))
        assertNotEquals(a, Servidor.espacoDe("https://a", "bia"))
        assertNotEquals(a, Servidor.espacoDe("https://b", "ana"))
        assertNotEquals(ESPACO_APARELHO, a)
    }
}
