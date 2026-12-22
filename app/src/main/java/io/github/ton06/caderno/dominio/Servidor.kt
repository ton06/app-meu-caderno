package io.github.ton06.caderno.dominio

import java.net.URI
import java.security.MessageDigest

sealed interface Endereco {
    data class Valido(val url: String) : Endereco
    data class Invalido(val motivo: String) : Endereco

    companion object {
        /** Só `https://`, sem barra no fim, sem credencial, consulta ou fragmento. */
        fun validar(texto: String): Endereco {
            val digitado = texto.trim()
            if (!digitado.startsWith("https://", ignoreCase = true)) return Invalido("Use um endereço https://.")
            val limpo = digitado.trimEnd('/')
            val uri = runCatching { URI(limpo) }.getOrNull() ?: return Invalido("Endereço inválido.")
            if (uri.host.isNullOrBlank()) return Invalido("Endereço inválido.")
            if (uri.rawUserInfo != null || uri.rawQuery != null || uri.rawFragment != null) {
                return Invalido("Use o endereço sem usuário, consulta ou fragmento.")
            }
            return Valido(limpo)
        }
    }
}

object Versao {
    const val ALVO = "26.11"

    fun compativel(versao: String): Boolean = versao.startsWith("$ALVO.")
}

/** Um servidor configurado; o segredo e a CA ficam no cofre, não aqui. */
data class Servidor(val url: String, val usuario: String, val temCa: Boolean) {
    val espaco: String get() = espacoDe(url, usuario)

    companion object {
        fun espacoDe(url: String, usuario: String): String {
            val hash = MessageDigest.getInstance("SHA-256").digest("$url\n$usuario".toByteArray())
            return "servidor:" + hash.joinToString("") { "%02x".format(it) }.take(16)
        }
    }
}
