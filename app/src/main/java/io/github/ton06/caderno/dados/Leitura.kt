package io.github.ton06.caderno.dados

import java.io.ByteArrayOutputStream
import java.io.InputStream

/** Lê no máximo [limite] bytes. `readNBytes` só existe a partir do Android 13. */
fun InputStream.lerAte(limite: Int): ByteArray {
    val saida = ByteArrayOutputStream()
    val bloco = ByteArray(64 * 1024)
    while (saida.size() < limite) {
        val lidos = read(bloco, 0, minOf(bloco.size, limite - saida.size()))
        if (lidos < 0) break
        saida.write(bloco, 0, lidos)
    }
    return saida.toByteArray()
}
