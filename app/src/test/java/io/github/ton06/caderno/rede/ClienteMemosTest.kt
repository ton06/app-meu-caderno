package io.github.ton06.caderno.rede

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class ClienteMemosTest {
    private fun cliente(s: ServidorFalso, token: String? = null) = ClienteMemos(s.url, AbrirConexao.https(null), token)

    private fun memos(pedido: Pedido): Pair<Int, String> = when {
        pedido.caminho == "/api/instance/profile" -> 200 to """{"version":"26.11.3","needsSetup":false}"""
        pedido.caminho == "/api/auth/signin" -> {
            val c = JSONObject(pedido.corpo).getJSONObject("passwordCredentials")
            if (c.getString("username") == "ana" && c.getString("password") == "certa") {
                200 to """{"user":{"name":"users/ana","username":"ana"},"accessToken":"curto"}"""
            } else {
                400 to """{"code":3,"message":"unmatched username and password"}"""
            }
        }
        pedido.caminho == "/api/users/ana/personalAccessTokens" && pedido.autorizacao == "Bearer curto" ->
            200 to """{"personalAccessToken":{"name":"x"},"token":"memos_pat_bom"}"""
        pedido.caminho == "/api/auth/me" && pedido.autorizacao == "Bearer memos_pat_bom" ->
            200 to """{"user":{"name":"users/ana","username":"ana"}}"""
        pedido.caminho == "/api/auth/me" -> 401 to """{"code":16,"message":"authentication required"}"""
        else -> 200 to "<html>spa</html>"
    }

    @Test
    fun versaoDoServidor() = ServidorFalso(responder = ::memos).use { s ->
        assertEquals("26.11.3", cliente(s).versao())
    }

    @Test
    fun entrarComSenhaCriaTokenPessoal() = ServidorFalso(responder = ::memos).use { s ->
        assertEquals(Entrada("ana", "memos_pat_bom"), cliente(s).entrarComSenha("ana", "certa"))
        val criacao = s.pedidos.single { it.caminho.endsWith("/personalAccessTokens") }
        assertEquals("Caderno Android", JSONObject(criacao.corpo).getString("description"))
        assertFalse(criacao.corpo.contains("certa"))
    }

    @Test
    fun senhaErrada() = ServidorFalso(responder = ::memos).use { s ->
        val erro = assertThrows(ErroDoServidor::class.java) { cliente(s).entrarComSenha("ana", "errada") }
        assertEquals(ErroDoServidor.CredenciaisIncorretas, erro)
        assertEquals("Usuário ou senha incorretos.", erro.message)
    }

    @Test
    fun tokenConferido() = ServidorFalso(responder = ::memos).use { s ->
        assertEquals("ana", cliente(s).conferirToken("memos_pat_bom"))
    }

    @Test
    fun tokenInvalido() = ServidorFalso(responder = ::memos).use { s ->
        val erro = assertThrows(ErroDoServidor::class.java) { cliente(s).conferirToken("memos_pat_ruim") }
        assertEquals("Token inválido ou expirado.", erro.message)
    }

    @Test
    fun paginaQueNaoEMemos() = ServidorFalso { 200 to "<html>spa</html>" }.use { s ->
        assertEquals(ErroDoServidor.NaoEhMemos, assertThrows(ErroDoServidor::class.java) { cliente(s).versao() })
    }

    @Test
    fun servidorDesligado() {
        val url = ServidorFalso { 200 to "{}" }.use { it.url }
        val erro = assertThrows(ErroDoServidor::class.java) { ClienteMemos(url, AbrirConexao.https(null)).versao() }
        assertEquals(ErroDoServidor.Inacessivel, erro)
    }

    @Test
    fun mensagemNuncaTrazOToken() = ServidorFalso { 500 to """{"message":"memos_pat_bom vazou"}""" }.use { s ->
        val erro = assertThrows(ErroDoServidor::class.java) { cliente(s, "memos_pat_bom").versao() }
        assertEquals("Não foi possível concluir a operação (HTTP 500).", erro.message)
    }
}
