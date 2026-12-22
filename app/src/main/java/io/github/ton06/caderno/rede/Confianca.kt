package io.github.ton06.caderno.rede

import android.annotation.SuppressLint
import java.io.ByteArrayInputStream
import java.security.KeyStore
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/** Confiança de um servidor: as CAs do sistema mais, se houver, a CA importada para ele. */
object Confianca {
    class CertificadoInvalido : Exception("O arquivo não contém um certificado válido (PEM ou DER).")

    /** Lê um ou mais certificados X.509 em PEM ou DER. */
    fun ler(bytes: ByteArray): List<X509Certificate> {
        val certificados = runCatching {
            CertificateFactory.getInstance("X.509").generateCertificates(ByteArrayInputStream(bytes))
                .filterIsInstance<X509Certificate>()
        }.getOrDefault(emptyList())
        if (certificados.isEmpty()) throw CertificadoInvalido()
        return certificados
    }

    /** Fábrica de sockets e o gerente de confiança que ela usa (o OkHttp pede os dois). */
    class Tls(val fabrica: SSLSocketFactory, val gerente: X509TrustManager)

    fun fabrica(ca: ByteArray?): Tls {
        val sistema = gerente(null)
        val gerente = if (ca == null) sistema else {
            val loja = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
                load(null, null)
                ler(ca).forEachIndexed { i, c -> setCertificateEntry("ca$i", c) }
            }
            Composta(sistema, gerente(loja))
        }
        val contexto = SSLContext.getInstance("TLS")
        contexto.init(null, arrayOf(gerente), null)
        return Tls(contexto.socketFactory, gerente)
    }

    private fun gerente(loja: KeyStore?): X509TrustManager {
        val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        tmf.init(loja)
        return tmf.trustManagers.filterIsInstance<X509TrustManager>().first()
    }

    /**
     * Aceita a cadeia que o sistema aceita ou que a CA importada assina. As duas
     * validações são as do próprio Android; nada é aceito sem passar por uma delas.
     */
    @SuppressLint("CustomX509TrustManager")
    private class Composta(private val sistema: X509TrustManager, private val importada: X509TrustManager) :
        X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>, authType: String) =
            sistema.checkClientTrusted(chain, authType)

        override fun checkServerTrusted(chain: Array<out X509Certificate>, authType: String) {
            try {
                sistema.checkServerTrusted(chain, authType)
            } catch (_: CertificateException) {
                importada.checkServerTrusted(chain, authType)
            }
        }

        override fun getAcceptedIssuers(): Array<X509Certificate> = sistema.acceptedIssuers + importada.acceptedIssuers
    }
}
