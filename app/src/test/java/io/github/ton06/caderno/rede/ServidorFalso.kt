package io.github.ton06.caderno.rede

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import java.net.InetSocketAddress
import java.security.KeyStore
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext

/** Pedido recebido pelo servidor falso, para os testes conferirem. */
data class Pedido(val metodo: String, val caminho: String, val autorizacao: String?, val corpo: String)

/**
 * Servidor HTTP(S) local do JDK que responde como o Memos nos casos de teste.
 * `responder` recebe o pedido e devolve status e corpo.
 */
class ServidorFalso(https: Boolean = false, private val responder: (Pedido) -> Pair<Int, String>) : AutoCloseable {
    val pedidos = mutableListOf<Pedido>()
    private val servidor: HttpServer = if (https) {
        HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply { httpsConfigurator = HttpsConfigurator(contextoDeTeste()) }
    } else {
        HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    }

    init {
        servidor.createContext("/") { troca -> atender(troca) }
        servidor.start()
    }

    val url: String get() = (if (servidor is HttpsServer) "https" else "http") + "://127.0.0.1:${servidor.address.port}"

    private fun atender(troca: HttpExchange) {
        val pedido = Pedido(
            troca.requestMethod,
            troca.requestURI.rawPath + (troca.requestURI.rawQuery?.let { "?$it" } ?: ""),
            troca.requestHeaders.getFirst("Authorization"),
            troca.requestBody.readBytes().decodeToString(),
        )
        synchronized(pedidos) { pedidos += pedido }
        val (status, corpo) = responder(pedido)
        val bytes = corpo.toByteArray()
        troca.responseHeaders.add("Content-Type", "application/json")
        troca.sendResponseHeaders(status, if (bytes.isEmpty()) -1 else bytes.size.toLong())
        if (bytes.isNotEmpty()) troca.responseBody.use { it.write(bytes) }
        troca.close()
    }

    override fun close() = servidor.stop(0)

    companion object {
        fun recurso(nome: String): ByteArray = ServidorFalso::class.java.getResourceAsStream("/tls/$nome")!!.readBytes()

        private fun contextoDeTeste(): SSLContext {
            val loja = KeyStore.getInstance("PKCS12").apply { load(recurso("servidor.p12").inputStream(), "teste".toCharArray()) }
            val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(loja, "teste".toCharArray()) }
            return SSLContext.getInstance("TLS").apply { init(kmf.keyManagers, null, null) }
        }
    }
}
