package io.github.ton06.caderno.rede

import io.github.ton06.caderno.sinc.ApiDeNotas
import io.github.ton06.caderno.sinc.NotaRemota
import org.json.JSONException
import org.json.JSONObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.security.cert.CertificateException
import java.time.Instant
import javax.net.ssl.SSLException

/**
 * Transporte HTTP. O OkHttp entra porque o `HttpURLConnection` do JDK, onde os
 * testes rodam, recusa `PATCH`, e o Memos não aceita outro jeito de editar.
 */
class AbrirConexao(internal val http: OkHttpClient) {
    /** Executa o pedido; falhas de rede e de certificado viram erros com mensagem fixa. */
    internal fun executar(pedido: Request): Pair<Int, ByteArray> = try {
        http.newCall(pedido).execute().use { it.code to it.body.bytes() }
    } catch (e: SSLException) {
        throw if (e.isCertificado()) ErroDoServidor.CertificadoNaoConfiavel else ErroDoServidor.Inacessivel
    } catch (_: IOException) {
        throw ErroDoServidor.Inacessivel
    } catch (_: IllegalArgumentException) {
        throw ErroDoServidor.Inacessivel // endereço que o OkHttp não aceita
    }

    private fun SSLException.isCertificado(): Boolean =
        generateSequence<Throwable>(this) { it.cause }.any { it is CertificateException } ||
            this is javax.net.ssl.SSLPeerUnverifiedException ||
            this is javax.net.ssl.SSLHandshakeException

    companion object {
        /** Com `tls`, só esse servidor confia na CA importada. */
        fun https(tls: Confianca.Tls?): AbrirConexao {
            val b = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .followRedirects(false)
                .followSslRedirects(false)
            if (tls != null) b.sslSocketFactory(tls.fabrica, tls.gerente)
            return AbrirConexao(b.build())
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
) : ApiDeNotas {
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

    override fun listar(): List<NotaRemota> {
        val notas = mutableListOf<NotaRemota>()
        var pagina = ""
        do {
            val consulta = "pageSize=1000&filter=" + codificar("parent == null") +
                (if (pagina.isNotEmpty()) "&pageToken=" + codificar(pagina) else "")
            val resposta = json(chamar("GET", "/api/memos?$consulta"))
            val lista = resposta.optJSONArray("memos")
            for (i in 0 until (lista?.length() ?: 0)) notas += nota(lista!!.getJSONObject(i))
            pagina = resposta.optString("nextPageToken")
        } while (pagina.isNotEmpty())
        return notas
    }

    override fun obter(id: String): NotaRemota? = try {
        nota(json(chamar("GET", "/api/memos/${codificar(id)}")))
    } catch (_: ErroDoServidor.NaoEncontrada) {
        null
    }

    /** O Memos ignora `pinned` na criação; a fixação vai num PATCH logo depois. */
    override fun criar(id: String, conteudo: String, fixada: Boolean, criadaEm: Long): NotaRemota {
        val corpo = JSONObject()
            .put("content", conteudo)
            .put("visibility", "PRIVATE")
            .put("state", "NORMAL")
            .put("createTime", Instant.ofEpochMilli(criadaEm).toString())
        val criada = nota(json(chamar("POST", "/api/memos?memoId=${codificar(id)}", corpo)))
        return if (fixada) atualizar(id, conteudo, true) else criada
    }

    override fun atualizar(id: String, conteudo: String, fixada: Boolean): NotaRemota {
        val corpo = JSONObject().put("name", "memos/$id").put("content", conteudo).put("pinned", fixada)
        return nota(json(chamar("PATCH", "/api/memos/${codificar(id)}?updateMask=content,pinned", corpo)))
    }

    override fun excluir(id: String) {
        try {
            chamar("DELETE", "/api/memos/${codificar(id)}")
        } catch (_: ErroDoServidor.NaoEncontrada) {
            // já não existe: é o resultado que se queria
        }
    }

    private fun nota(o: JSONObject): NotaRemota {
        val nome = o.optString("name").ifEmpty { throw ErroDoServidor.NaoEhMemos }
        val criada = data(o.optString("createTime"))
        return NotaRemota(
            id = nome.substringAfterLast('/'),
            conteudo = o.optString("content"),
            fixada = o.optBoolean("pinned"),
            criadaEm = criada,
            atualizadaEm = data(o.optString("updateTime")).takeIf { it > 0 } ?: criada,
            arquivada = o.optString("state") == "ARCHIVED",
        )
    }

    private fun data(texto: String): Long = runCatching { Instant.parse(texto).toEpochMilli() }.getOrDefault(0L)

    internal fun chamar(metodo: String, caminho: String, corpo: JSONObject? = null, token: String? = this.token): Resposta {
        val tipo = "application/json".toMediaType()
        val envio = corpo?.toString()?.toRequestBody(tipo)
            ?: if (metodo == "POST" || metodo == "PATCH") "".toRequestBody(tipo) else null
        val pedido = Request.Builder()
            .url(base + caminho)
            .method(metodo, envio)
            .header("Accept", "application/json")
            .apply { token?.let { header("Authorization", "Bearer $it") } }
            .build()
        val (status, bytes) = conexao.executar(pedido)
        val texto = bytes.decodeToString()
        when (status) {
            in 200..299 -> return Resposta(status, texto)
            401 -> throw ErroDoServidor.TokenInvalido
            403 -> throw ErroDoServidor.SemPermissao
            404 -> throw ErroDoServidor.NaoEncontrada
            409 -> throw ErroDoServidor.JaExiste
            else -> throw ErroDoServidor.Http(status)
        }
    }

    internal fun json(resposta: Resposta): JSONObject = try {
        JSONObject(resposta.corpo)
    } catch (_: JSONException) {
        throw ErroDoServidor.NaoEhMemos
    }

    companion object {
        const val DESCRICAO_DO_TOKEN = "Caderno Android"
        private const val TEMPO_LIMITE_MS = 15_000

        private fun codificar(texto: String) = URLEncoder.encode(texto, "UTF-8").replace("+", "%20")

        internal fun caminho(nome: String) = nome.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
    }
}
