package io.github.ton06.caderno.dados

/** Cifra segredos (tokens e CAs) antes de irem para o disco. */
interface Cofre {
    fun cifrar(claro: ByteArray): ByteArray
    fun decifrar(cifrado: ByteArray): ByteArray
}
