package io.github.ton06.caderno.dados

import io.github.ton06.caderno.rede.ClienteFundos
import java.io.File
import java.security.MessageDigest

/**
 * Cópia no aparelho das imagens aplicadas, para o fundo aparecer sem rede.
 * Guarda só as escolhidas (sabatina 08, P4); a pasta fica fora do backup.
 */
class CacheDeFundos(private val pasta: File) {
    private fun dir(espaco: String): File {
        val nome = MessageDigest.getInstance("SHA-256").digest(espaco.toByteArray())
            .take(8).joinToString("") { "%02x".format(it) }
        return File(pasta, nome)
    }

    private fun arquivo(espaco: String, id: String): File {
        require(ClienteFundos.idValido(id)) { "id de plano de fundo inválido" }
        return File(dir(espaco), id)
    }

    fun ler(espaco: String, id: String): ByteArray? =
        arquivo(espaco, id).takeIf { it.isFile }?.readBytes()

    fun guardar(espaco: String, id: String, imagem: ByteArray) {
        val destino = arquivo(espaco, id)
        destino.parentFile?.mkdirs()
        val temporario = File(destino.parentFile, "$id.parcial")
        temporario.writeBytes(imagem)
        if (!temporario.renameTo(destino)) {
            temporario.delete()
            error("não foi possível guardar o plano de fundo")
        }
    }

    /** Apaga as imagens do espaço que não estão mais escolhidas. */
    fun manterSo(espaco: String, ids: Set<String>) {
        dir(espaco).listFiles()?.filter { it.name !in ids }?.forEach { it.delete() }
    }
}
