package io.github.ton06.caderno.rede

import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.cert.CertificateException
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLException
import javax.net.ssl.SSLSocketFactory

fun interface AbrirConexao {
    fun abrir(url: URL): HttpURLConnection

    companion object {
        /** Conexão real; com `fabrica`, só esse servidor confia na CA importada. */
        fun https(fabrica: SSLSocketFactory?) = AbrirConexao { url ->
            (url.openConnection() as HttpURLConnection).also { c ->
                if (c is HttpsURLConnection && fabrica != null) c.sslSocketFactory = fabrica
            }
        }
    }
}

data class Entrada(val usuario: String, val token: String)

/**
 * Cliente da API REST do Memos 26.11 (`/api/...`). As chamadas bloqueiam:
 * quem chama roda em `Dispatchers.IO`.
 */
class ClienteMemos(
    private val base: String,
    private val conexao: AbrirConexao,
    private val token: String? = null,
) {
    internal data class Resposta(val status: Int, val corpo: String)

    fun versao(): String = json(chamar("GET", "/api/instance/profile")).optString("version")

    fun entrarComSenha(usuario: String, senha: String): Entrada {
        val pedido = JSONObject().put(
            "passwordCredentials", JSONObject().put("username", usuario).put("password", senha),
        )
        val sessao = try {
            json(chamar("POST", "/api/auth/signin", pedido))
        } catch (e: ErroDoServidor.Http) {
            if (e.status == 400) throw ErroDoServidor.CredenciaisIncorretas else throw e
        } catch (_: ErroDoServidor.TokenInvalido) {
            throw ErroDoServidor.CredenciaisIncorretas
        }
        val acesso = sessao.optString("accessToken").ifEmpty { throw ErroDoServidor.NaoEhMemos }
        val conta = sessao.optJSONObject("user") ?: throw ErroDoServidor.NaoEhMemos
        val nome = conta.optString("name").ifEmpty { throw ErroDoServidor.NaoEhMemos }
        val criado = json(
            chamar(
                "POST", "/api/${caminho(nome)}/personalAccessTokens",
                JSONObject().put("description", DESCRICAO_DO_TOKEN), acesso,
            ),
        )
        val pessoal = criado.optString("token").ifEmpty { throw ErroDoServidor.NaoEhMemos }
        return Entrada(conta.optString("username").ifEmpty { nome.substringAfterLast('/') }, pessoal)
    }

    /** Confere um token pessoal e devolve o usuário dono dele. */
    fun conferirToken(pessoal: String): String {
        val eu = json(chamar("GET", "/api/auth/me", token = pessoal))
        val conta = eu.optJSONObject("user") ?: eu
        return conta.optString("username").ifEmpty { throw ErroDoServidor.NaoEhMemos }
    }

    internal fun chamar(metodo: String, caminho: String, corpo: JSONObject? = null, token: String? = this.token): Resposta {
        val c = try {
            conexao.abrir(URL(base + caminho))
        } catch (_: IOException) {
            throw ErroDoServidor.Inacessivel
        }
        try {
            c.requestMethod = metodo
            c.connectTimeout = TEMPO_LIMITE_MS
            c.readTimeout = TEMPO_LIMITE_MS
            c.instanceFollowRedirects = false
            c.useCaches = false
            c.setRequestProperty("Accept", "application/json")
            token?.let { c.setRequestProperty("Authorization", "Bearer $it") }
            if (corpo != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json")
                c.outputStream.use { it.write(corpo.toString().toByteArray()) }
            }
            val status = c.responseCode
            val fluxo = if (status in 200..299) c.inputStream else c.errorStream
            val texto = fluxo?.use { it.readBytes().decodeToString() }.orEmpty()
            when (status) {
                in 200..299 -> return Resposta(status, texto)
                401 -> throw ErroDoServidor.TokenInvalido
                403 -> throw ErroDoServidor.SemPermissao
                404 -> throw ErroDoServidor.NaoEncontrada
                409 -> throw ErroDoServidor.JaExiste
                else -> throw ErroDoServidor.Http(status)
            }
        } catch (e: ErroDoServidor) {
            throw e
        } catch (e: SSLException) {
            throw if (e.isCertificado()) ErroDoServidor.CertificadoNaoConfiavel else ErroDoServidor.Inacessivel
        } catch (_: IOException) {
            throw ErroDoServidor.Inacessivel
        } finally {
            c.disconnect()
        }
    }

    private fun SSLException.isCertificado(): Boolean =
        generateSequence<Throwable>(this) { it.cause }.any { it is CertificateException } ||
            this is javax.net.ssl.SSLPeerUnverifiedException ||
            this is javax.net.ssl.SSLHandshakeException

    internal fun json(resposta: Resposta): JSONObject = try {
        JSONObject(resposta.corpo)
    } catch (_: JSONException) {
        throw ErroDoServidor.NaoEhMemos
    }

    companion object {
        const val DESCRICAO_DO_TOKEN = "Caderno Android"
        private const val TEMPO_LIMITE_MS = 15_000

        internal fun caminho(nome: String) = nome.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
    }
}
