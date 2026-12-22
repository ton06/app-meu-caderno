package io.github.ton06.caderno.sinc

import java.security.MessageDigest

/**
 * Versão de uma nota para saber se ela mudou: o Memos 26.11.3 não atualiza o
 * `updateTime` nas edições, então a versão é o conteúdo e a fixação.
 */
object Impressao {
    fun de(conteudo: String, fixada: Boolean): String =
        MessageDigest.getInstance("SHA-256").digest("$fixada\n$conteudo".toByteArray())
            .joinToString("") { "%02x".format(it) }
}
