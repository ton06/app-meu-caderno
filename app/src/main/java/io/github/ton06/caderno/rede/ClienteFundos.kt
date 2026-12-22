package io.github.ton06.caderno.rede

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONException
import org.json.JSONObject
import java.net.URLEncoder

/** Imagem da galeria compartilhada do homelab. */
data class Fundo(val id: String, val nome: String)

/** A galeria de planos de fundo, vista pelo app; o teste usa uma galeria em memória. */
interface ApiDeFundos {
    /** `false` quando o servidor responde, mas não tem a galeria. */
    fun disponivel(): Boolean
    fun listar(): List<Fundo>
    fun baixar(id: String): ByteArray
    fun enviar(nome: String, imagem: ByteArray): Fundo
    fun excluir(id: String)
}

/**
 * Cliente de `home-lab/caderno/backgrounds.py`, atrás do mesmo endereço do
 * Memos e com o mesmo token pessoal (o serviço confere em `/api/auth/me`).
 */
class ClienteFundos(base: String, private val conexao: AbrirConexao, private val token: String) : ApiDeFundos {
    private val base = base.trimEnd('/') + "/backgrounds"

    override fun disponivel(): Boolean {
        val (status, corpo) = conexao.executar(Request.Builder().url("$base/health").get().build())
        // O Memos responde a página da web (200, HTML) a qualquer rota que não conhece.
        if (status !in 200..299) return false
        return try {
            JSONObject(corpo.decodeToString()).optString("status") == "ok"
        } catch (_: JSONException) {
            false
        }
    }

    override fun listar(): List<Fundo> {
        val lista = try {
            JSONObject(pedir("GET", "/").decodeToString()).optJSONArray("backgrounds")
        } catch (_: JSONException) {
            null
        } ?: throw ErroDoServidor.Http(200)
        return (0 until lista.length()).mapNotNull { i ->
            val o = lista.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id")
            if (idValido(id)) Fundo(id, o.optString("name").ifBlank { "Plano de fundo" }) else null
        }
    }

    override fun baixar(id: String): ByteArray = pedir("GET", "/" + exigirId(id))

    override fun enviar(nome: String, imagem: ByteArray): Fundo {
        if (imagem.size > LIMITE_DA_IMAGEM) throw ErroDoServidor.ImagemGrandeDemais
        if (imagem.isEmpty() || tipo(imagem) == null) throw ErroDoServidor.ImagemInvalida
        val corpo = imagem.toRequestBody((tipo(imagem) ?: "application/octet-stream").toMediaType())
        // Como a web: `encodeURIComponent` no nome; o serviço decodifica.
        val resposta = pedir("POST", "/", corpo, "X-File-Name" to URLEncoder.encode(nome, "UTF-8").replace("+", "%20"))
        val o = try {
            JSONObject(resposta.decodeToString())
        } catch (_: JSONException) {
            throw ErroDoServidor.Http(201)
        }
        val id = o.optString("id")
        if (!idValido(id)) throw ErroDoServidor.Http(201)
        return Fundo(id, o.optString("name").ifBlank { nome })
    }

    override fun excluir(id: String) {
        pedir("DELETE", "/" + exigirId(id))
    }

    private fun pedir(metodo: String, caminho: String, corpo: RequestBody? = null, cabecalho: Pair<String, String>? = null): ByteArray {
        val pedido = Request.Builder()
            .url(base + caminho)
            .method(metodo, corpo)
            .header("Authorization", "Bearer $token")
            .apply { cabecalho?.let { header(it.first, it.second) } }
            .build()
        val (status, bytes) = conexao.executar(pedido)
        when (status) {
            in 200..299 -> return bytes
            401 -> throw ErroDoServidor.TokenInvalido
            403 -> throw ErroDoServidor.SemPermissao
            404 -> throw ErroDoServidor.FundoNaoEncontrado
            413 -> throw ErroDoServidor.GaleriaCheia // o limite por imagem já foi conferido aqui
            415 -> throw ErroDoServidor.ImagemInvalida
            else -> throw ErroDoServidor.Http(status)
        }
    }

    companion object {
        const val LIMITE_DA_IMAGEM = 10 * 1024 * 1024
        private val ID = Regex("""[0-9a-f]{32}\.(?:png|jpg|webp)""")

        /** Mesmo formato que o serviço aceita; também protege o nome do arquivo no cache. */
        fun idValido(id: String) = ID.matches(id)

        private fun exigirId(id: String) = id.also { if (!idValido(it)) throw ErroDoServidor.FundoNaoEncontrado }

        /** Tipo pela assinatura dos primeiros bytes, como o serviço confere. */
        fun tipo(b: ByteArray): String? = when {
            b.size >= 8 && b.copyOfRange(0, 8).contentEquals(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) -> "image/png"
            b.size >= 3 && b[0] == 0xFF.toByte() && b[1] == 0xD8.toByte() && b[2] == 0xFF.toByte() -> "image/jpeg"
            b.size >= 12 && b.copyOfRange(0, 4).decodeToString() == "RIFF" && b.copyOfRange(8, 12).decodeToString() == "WEBP" -> "image/webp"
            else -> null
        }
    }
}
