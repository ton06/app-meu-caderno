package io.github.ton06.caderno.sinc

import io.github.ton06.caderno.dados.Configuracao
import io.github.ton06.caderno.dados.NotaDao
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.TAG_DE_CONFLITO
import io.github.ton06.caderno.rede.ErroDoServidor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Sincroniza o espaço ativo, uma execução por vez no processo, e publica o
 * estado para o cabeçalho e as mensagens para a tela.
 */
class Sincronizacao(
    private val configuracao: Configuracao,
    private val dao: NotaDao,
    private val api: (espaco: String) -> ApiDeNotas?,
) {
    private val trava = Mutex()
    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando
    private val _mensagens = MutableSharedFlow<String>(extraBufferCapacity = 8, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val mensagens: SharedFlow<String> = _mensagens

    /** Devolve o erro, se houve; `null` quando deu certo ou não há servidor ativo. */
    suspend fun executar(avisarErro: Boolean = false): ErroDoServidor? {
        val espaco = configuracao.espacoAtivo.value
        if (espaco == ESPACO_APARELHO) return null
        val cliente = api(espaco) ?: return null
        return trava.withLock {
            _sincronizando.value = true
            try {
                val r = withContext(Dispatchers.IO) { Sincronizador(dao, cliente).sincronizar(espaco) }
                r.avisos.distinct().forEach { _mensagens.tryEmit(it) }
                if (r.copias > 0) _mensagens.tryEmit("${r.copias} cópia(s) em conflito criadas; procure por $TAG_DE_CONFLITO.")
                null
            } catch (e: ErroDoServidor) {
                if (avisarErro || e !is ErroDoServidor.Inacessivel) _mensagens.tryEmit("Sincronização: ${e.message}")
                e
            } finally {
                _sincronizando.value = false
            }
        }
    }
}
