package io.github.ton06.caderno.dados

import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Servidor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Base64

/**
 * Servidores configurados e o espaço ativo. Endereço e usuário ficam em claro;
 * token e CA, só cifrados pelo [Cofre].
 */
class Configuracao(private val prefs: SharedPreferences, private val cofre: Cofre) {
    private val _servidores = MutableStateFlow(lerServidores())
    val servidores: StateFlow<List<Servidor>> = _servidores.asStateFlow()

    private val _espacoAtivo = MutableStateFlow(
        prefs.getString(CHAVE_ATIVO, null)?.takeIf { e -> e == ESPACO_APARELHO || _servidores.value.any { it.espaco == e } }
            ?: ESPACO_APARELHO,
    )
    val espacoAtivo: StateFlow<String> = _espacoAtivo.asStateFlow()

    fun servidorAtivo(): Servidor? = _servidores.value.firstOrNull { it.espaco == _espacoAtivo.value }

    fun conectar(servidor: Servidor, token: String, ca: ByteArray?) {
        val espaco = servidor.espaco
        val lista = _servidores.value.filterNot { it.espaco == espaco } + servidor.copy(temCa = ca != null)
        prefs.edit {
            putString(chaveToken(espaco), codificar(token.toByteArray()))
            if (ca != null) putString(chaveCa(espaco), codificar(ca)) else remove(chaveCa(espaco))
            putString(CHAVE_SERVIDORES, escrever(lista))
            putString(CHAVE_ATIVO, espaco)
        }
        _servidores.value = lista
        _espacoAtivo.value = espaco
    }

    fun ativar(espaco: String) {
        if (espaco != ESPACO_APARELHO && _servidores.value.none { it.espaco == espaco }) return
        prefs.edit { putString(CHAVE_ATIVO, espaco) }
        _espacoAtivo.value = espaco
    }

    /** Apaga a credencial e a CA; as notas do espaço continuam no banco. */
    fun sair(espaco: String) {
        val lista = _servidores.value.filterNot { it.espaco == espaco }
        prefs.edit {
            remove(chaveToken(espaco))
            remove(chaveCa(espaco))
            putString(CHAVE_SERVIDORES, escrever(lista))
            if (_espacoAtivo.value == espaco) putString(CHAVE_ATIVO, ESPACO_APARELHO)
        }
        _servidores.value = lista
        if (_espacoAtivo.value == espaco) _espacoAtivo.value = ESPACO_APARELHO
    }

    /** A pergunta "enviar as notas do aparelho?" é feita uma vez por servidor. */
    fun perguntouEnvio(espaco: String): Boolean = prefs.getBoolean(chavePergunta(espaco), false)

    fun marcarPerguntado(espaco: String) = prefs.edit { putBoolean(chavePergunta(espaco), true) }

    fun token(espaco: String): String? = ler(chaveToken(espaco))?.decodeToString()

    fun ca(espaco: String): ByteArray? = ler(chaveCa(espaco))

    private fun ler(chave: String): ByteArray? = prefs.getString(chave, null)?.let {
        runCatching { cofre.decifrar(Base64.getDecoder().decode(it)) }.getOrNull()
    }

    private fun codificar(claro: ByteArray): String = Base64.getEncoder().encodeToString(cofre.cifrar(claro))

    private fun lerServidores(): List<Servidor> {
        val texto = prefs.getString(CHAVE_SERVIDORES, null) ?: return emptyList()
        val lista = runCatching { JSONArray(texto) }.getOrNull() ?: return emptyList()
        return (0 until lista.length()).mapNotNull { i ->
            lista.optJSONObject(i)?.let { Servidor(it.optString("url"), it.optString("usuario"), it.optBoolean("temCa")) }
        }
    }

    private fun escrever(lista: List<Servidor>): String = JSONArray(
        lista.map { JSONObject().put("url", it.url).put("usuario", it.usuario).put("temCa", it.temCa) },
    ).toString()

    private companion object {
        const val CHAVE_SERVIDORES = "servidores"
        const val CHAVE_ATIVO = "espacoAtivo"
        fun chaveToken(espaco: String) = "token:$espaco"
        fun chaveCa(espaco: String) = "ca:$espaco"
        fun chavePergunta(espaco: String) = "perguntouEnvio:$espaco"
    }
}
