package io.github.ton06.caderno.dados

import java.io.File
import java.io.IOException

/** A foto do perfil, só neste aparelho; a pasta fica fora do backup. */
class FotoDePerfil(private val pasta: File) {
    private val arquivo = File(pasta, "foto")

    fun ler(): ByteArray? = arquivo.takeIf { it.isFile }?.readBytes()

    fun guardar(imagem: ByteArray) {
        pasta.mkdirs()
        val temporario = File(pasta, "foto.parcial")
        temporario.writeBytes(imagem)
        if (!temporario.renameTo(arquivo)) {
            temporario.delete()
            throw IOException("não foi possível guardar a foto")
        }
    }

    fun remover() {
        arquivo.delete()
    }
}
