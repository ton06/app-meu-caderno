package io.github.ton06.caderno.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import io.github.ton06.caderno.dados.PreferenciaDeBloqueio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A confirmação que a Activity deve abrir; uma resposta consome o pedido (D5). */
enum class Pedido { DESBLOQUEAR, LIGAR, DESLIGAR }

enum class AvisoDoBloqueio { SEM_BLOQUEIO_DE_TELA, DESATIVADO }

data class EstadoDoBloqueio(val ligado: Boolean, val bloqueado: Boolean, val aviso: AvisoDoBloqueio? = null)

/**
 * Regras do bloqueio do app (spec 03). Um ViewModel novo é uma abertura nova:
 * com o bloqueio ligado, nasce bloqueado (D2). O prazo de 30 segundos usa só
 * a memória e o relógio monotônico (D3).
 */
class BloqueioViewModel(
    private val prefs: PreferenciaDeBloqueio,
    private val temBloqueioDeTela: () -> Boolean,
    private val relogio: () -> Long = SystemClock::elapsedRealtime,
) : ViewModel() {
    private val _estado = MutableStateFlow(criarEstado())
    val estado: StateFlow<EstadoDoBloqueio> = _estado.asStateFlow()

    private var pedido: Pedido? = null
    /** Instante em que o app ficou fora de primeiro plano; `null` quando está visível. */
    private var saidaEm: Long? = null
    /** Se a tela bloqueada ainda pode abrir a confirmação sozinha. */
    private var podeOferecer = true
    private var bloqueadoAnteriormente = _estado.value.bloqueado

    /** `onStart`: volta ao primeiro plano ou reabre. */
    fun aoEntrar() {
        var ligado = _estado.value.ligado
        var aviso = avisoPendente()
        var bloqueado = _estado.value.bloqueado || (ligado && passouDoPrazo())
        saidaEm = null
        if (!temBloqueioDeTela() && ligado) {
            desligar()
            ligado = false
            bloqueado = false
            aviso = AvisoDoBloqueio.DESATIVADO
        }
        if (bloqueado && !bloqueadoAnteriormente) podeOferecer = true
        bloqueadoAnteriormente = bloqueado
        _estado.value = EstadoDoBloqueio(ligado = ligado, bloqueado = bloqueado, aviso = aviso)
    }

    /** `onStop`: anota o instante da saída de primeiro plano. */
    fun aoSair() {
        saidaEm = relogio()
    }

    /** Pede uma confirmação; devolve `true` quando a Activity deve abri-la. */
    fun pedir(pedido: Pedido): Boolean {
        if (pedido == Pedido.LIGAR && !temBloqueioDeTela()) {
            this.pedido = null
            _estado.value = _estado.value.copy(aviso = AvisoDoBloqueio.SEM_BLOQUEIO_DE_TELA)
            return false
        }
        if (pedido == Pedido.DESBLOQUEAR && !temBloqueioDeTela()) {
            this.pedido = null
            desligarAposPedido()
            return false
        }
        this.pedido = pedido
        return true
    }

    /** Resposta da confirmação ao último pedido; sem pedido, é ignorada. */
    fun responder(confirmou: Boolean) {
        val pedido = this.pedido ?: return
        this.pedido = null
        if (!confirmou) return
        when (pedido) {
            Pedido.DESBLOQUEAR -> if (temBloqueioDeTela()) {
                bloqueadoAnteriormente = false
                _estado.value = _estado.value.copy(bloqueado = false, aviso = null)
            } else {
                desligarAposPedido()
            }
            Pedido.LIGAR -> if (temBloqueioDeTela()) {
                prefs.ligado = true
                saidaEm = null // o pedido veio da tela do Perfil, com o app aberto; a demora no diálogo não conta
                _estado.value = _estado.value.copy(ligado = true, aviso = null)
            } else {
                _estado.value = _estado.value.copy(aviso = AvisoDoBloqueio.SEM_BLOQUEIO_DE_TELA)
            }
            Pedido.DESLIGAR -> {
                prefs.ligado = false
                bloqueadoAnteriormente = false
                // O aviso de desativação pendente segue até a pessoa fechá-lo; só quem fecha é fecharAviso.
                _estado.value = _estado.value.copy(ligado = false, bloqueado = false, aviso = avisoPendente())
            }
        }
    }

    /** `true` uma vez por bloqueio: a tela bloqueada abre a confirmação sozinha (D8). */
    fun podeOferecer(): Boolean {
        // Com um pedido em curso, a resposta dele vai chegar depois do onStart (D6); não abre outra.
        if (!_estado.value.bloqueado || !podeOferecer || pedido != null) return false
        podeOferecer = false
        return true
    }

    fun fecharAviso() {
        if (_estado.value.aviso == AvisoDoBloqueio.DESATIVADO) prefs.desativacaoPorAvisar = false
        _estado.value = _estado.value.copy(aviso = null)
    }

    private fun criarEstado(): EstadoDoBloqueio {
        var ligado = prefs.ligado
        var aviso = avisoPendente()
        // D7: a tela do Android responde sucesso sem bloqueio de tela; só esta conferência impede ligar sem proteção.
        if (ligado && !temBloqueioDeTela()) {
            desligar()
            ligado = false
            aviso = AvisoDoBloqueio.DESATIVADO
        }
        return EstadoDoBloqueio(ligado = ligado, bloqueado = ligado, aviso = aviso)
    }

    private fun passouDoPrazo(): Boolean {
        val saiu = saidaEm ?: return false
        // A confirmação de desbloqueio abre sozinha sobre o app e o põe em onStop; a volta dela fica para responder (D6).
        if (pedido == Pedido.DESBLOQUEAR) return false
        return relogio() - saiu >= PRAZO_MS
    }

    private fun avisoPendente(): AvisoDoBloqueio? =
        if (!prefs.ligado && prefs.desativacaoPorAvisar) AvisoDoBloqueio.DESATIVADO else null

    /** O aparelho não tem mais bloqueio de tela: desliga e deixa o aviso para depois (R16). */
    private fun desligar() {
        prefs.ligado = false
        prefs.desativacaoPorAvisar = true
    }

    private fun desligarAposPedido() {
        desligar()
        bloqueadoAnteriormente = false
        _estado.value = EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = AvisoDoBloqueio.DESATIVADO)
    }

    companion object {
        const val PRAZO_MS = 30_000L
    }
}
