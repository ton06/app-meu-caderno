package io.github.ton06.caderno.rede

import okhttp3.OkHttpClient
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ClienteFundosTest {
    private val id = "0123456789abcdef0123456789abcdef.png"
    private val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3)

    private fun galeria(p: Pedido): Pair<Int, String> = when {
        p.caminho == "/backgrounds/health" -> 200 to """{"status":"ok"}"""
        p.autorizacao != "Bearer memos_pat_bom" -> 401 to "{}"
        p.metodo == "GET" && p.caminho == "/backgrounds/" ->
            200 to """{"backgrounds":[{"id":"$id","name":"Praia"},{"id":"../segredo","name":"x"}]}"""
        p.metodo == "POST" -> 201 to """{"id":"$id","name":"Praia à tarde.png"}"""
        p.metodo == "DELETE" && p.caminho == "/backgrounds/$id" -> 200 to "{}"
        else -> 404 to """{"error":"Plano de fundo não encontrado."}"""
    }

    private fun cliente(s: ServidorFalso) = ClienteFundos(s.url, AbrirConexao(OkHttpClient()), "memos_pat_bom")

    @Test
    fun saudeComGaleria() = ServidorFalso(responder = ::galeria).use { s ->
        assertTrue(cliente(s).disponivel())
    }

    @Test
    fun memosSemGaleriaRespondeAPaginaDaWeb() = ServidorFalso { 200 to "<!doctype html><title>Memos</title>" }.use { s ->
        assertFalse(cliente(s).disponivel())
    }

    @Test
    fun saudeAusente() = ServidorFalso { 404 to "{}" }.use { s ->
        assertFalse(cliente(s).disponivel())
    }

    @Test
    fun listaComTokenEIgnoraIdsInvalidos() = ServidorFalso(responder = ::galeria).use { s ->
        assertEquals(listOf(Fundo(id, "Praia")), cliente(s).listar())
        assertEquals("Bearer memos_pat_bom", s.pedidos.last().autorizacao)
    }

    @Test
    fun tokenRecusado() = ServidorFalso(responder = ::galeria).use { s ->
        assertThrows(ErroDoServidor.TokenInvalido::class.java) {
            ClienteFundos(s.url, AbrirConexao(OkHttpClient()), "outro").listar()
        }
        Unit
    }

    @Test
    fun baixaAImagem() = ServidorFalso(binario = { if (it.caminho == "/backgrounds/$id") png else null }, responder = ::galeria).use { s ->
        assertArrayEquals(png, cliente(s).baixar(id))
        assertThrows(ErroDoServidor.FundoNaoEncontrado::class.java) { cliente(s).baixar("ffffffffffffffffffffffffffffffff.png") }
        assertThrows(ErroDoServidor.FundoNaoEncontrado::class.java) { cliente(s).baixar("../segredo") }
        Unit
    }

    @Test
    fun enviaComONomeCodificado() = ServidorFalso(responder = ::galeria).use { s ->
        val fundo = cliente(s).enviar("Praia à tarde.png", png)
        assertEquals(Fundo(id, "Praia à tarde.png"), fundo)
        val p = s.pedidos.last()
        assertEquals("POST", p.metodo)
        assertArrayEquals(png, p.bytes)
        assertEquals("Praia%20%C3%A0%20tarde.png", p.cabecalhos["X-file-name"] ?: p.cabecalhos["X-File-Name"])
    }

    @Test
    fun imagemGrandeOuInvalidaNemSaiDoAparelho() = ServidorFalso(responder = ::galeria).use { s ->
        val grande = png + ByteArray(ClienteFundos.LIMITE_DA_IMAGEM)
        assertThrows(ErroDoServidor.ImagemGrandeDemais::class.java) { cliente(s).enviar("grande.png", grande) }
        assertThrows(ErroDoServidor.ImagemInvalida::class.java) { cliente(s).enviar("nota.txt", "texto".toByteArray()) }
        assertTrue(s.pedidos.isEmpty())
    }

    @Test
    fun galeriaCheia() = ServidorFalso { 413 to """{"error":"A galeria compartilhada atingiu o limite de 100 MB."}""" }.use { s ->
        val erro = assertThrows(ErroDoServidor.GaleriaCheia::class.java) { cliente(s).enviar("a.png", png) }
        assertEquals("A galeria compartilhada atingiu o limite de 100 MB.", erro.message)
    }

    @Test
    fun exclui() = ServidorFalso(responder = ::galeria).use { s ->
        cliente(s).excluir(id)
        assertEquals("DELETE", s.pedidos.last().metodo)
    }
}
