package io.github.ton06.caderno.dados

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * AES-256-GCM com a chave dentro do Android Keystore (princípio 5): a chave
 * nunca sai do Keystore, e o arquivo cifrado não serve em outro aparelho.
 * Formato: 12 bytes de IV seguidos do texto cifrado com a etiqueta.
 */
class CofreKeystore(private val apelido: String = "caderno-segredos") : Cofre {
    private fun chave(): SecretKey {
        val loja = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (loja.getKey(apelido, null) as? SecretKey)?.let { return it }
        val gerador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gerador.init(
            KeyGenParameterSpec.Builder(apelido, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return gerador.generateKey()
    }

    override fun cifrar(claro: ByteArray): ByteArray {
        val cifra = Cipher.getInstance(TRANSFORMACAO).apply { init(Cipher.ENCRYPT_MODE, chave()) }
        return cifra.iv + cifra.doFinal(claro)
    }

    override fun decifrar(cifrado: ByteArray): ByteArray {
        val cifra = Cipher.getInstance(TRANSFORMACAO)
        cifra.init(Cipher.DECRYPT_MODE, chave(), GCMParameterSpec(128, cifrado, 0, 12))
        return cifra.doFinal(cifrado, 12, cifrado.size - 12)
    }

    private companion object {
        const val TRANSFORMACAO = "AES/GCM/NoPadding"
    }
}
