package io.github.ton06.caderno.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ton06.caderno.dados.CacheDeFundos
import io.github.ton06.caderno.dados.PreferenciasDeAparencia
import io.github.ton06.caderno.dominio.Alvo
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
import io.github.ton06.caderno.rede.ApiDeFundos
import io.github.ton06.caderno.rede.ClienteFundos
import io.github.ton06.caderno.rede.ErroDoServidor
import io.github.ton06.caderno.rede.Fundo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream

enum class EstadoDaGaleria { SEM_SERVIDOR, CARREGANDO, AUSENTE, INACESSIVEL, DISPONIVEL }

data class EstadoAparencia(
    val tema: Tema = Tema.SISTEMA,
    val papelDeCarta: Boolean = false,
    val galeria: EstadoDaGaleria = EstadoDaGaleria.SEM_SERVIDOR,
    val fundos: List<Fundo> = emptyList(),
    val miniaturas: Map<String, ByteArray> = emptyMap(),
    val escolhidos: Map<Alvo, String> = emptyMap(),
    /** Imagens aplicadas, lidas do cache do aparelho. */
    val imagens: Map<Alvo, ByteArray> = emptyMap(),
    val ocupado: Boolean = false,
    val erro: String? = null,
    val aviso: String? = null,
)

class AparenciaViewModel(
    private val prefs: PreferenciasDeAparencia,
    private val cache: CacheDeFundos,
    espacoAtivo: StateFlow<String>,
    private val galeriaDe: (String) -> ApiDeFundos?,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoAparencia(tema = prefs.tema, papelDeCarta = prefs.papelDeCarta))
    val estado: StateFlow<EstadoAparencia> = _estado
    // Canal: o aviso de fundo que sumiu sai ao abrir o app, antes de a tela escutar.
    private val _mensagens = Channel<String>(Channel.BUFFERED)
    val mensagens: Flow<String> = _mensagens.receiveAsFlow()
    private var espaco = espacoAtivo.value
    private var carga: Job? = null

    init {
        viewModelScope.launch { espacoAtivo.collect { trocarDeEspaco(it) } }
    }

    fun tema(t: Tema) {
        prefs.tema = t
        _estado.update { it.copy(tema = t) }
    }

    fun papelDeCarta(ligado: Boolean) {
        prefs.papelDeCarta = ligado
        _estado.update { it.copy(papelDeCarta = ligado) }
    }

    private suspend fun trocarDeEspaco(novo: String) {
        espaco = novo
        val escolhidos = Alvo.entries.mapNotNull { a -> prefs.fundo(novo, a)?.let { a to it } }.toMap()
        val imagens = withContext(io) {
            escolhidos.mapNotNull { (a, id) -> runCatching { cache.ler(novo, id) }.getOrNull()?.let { a to it } }.toMap()
        }
        _estado.update {
            it.copy(escolhidos = escolhidos, imagens = imagens, fundos = emptyList(), miniaturas = emptyMap(), erro = null, aviso = null)
        }
        atualizarGaleria()
    }

    /** Busca a galeria; sem rede, os fundos guardados continuam (R4). */
    fun atualizarGaleria() {
        carga?.cancel()
        val alvo = espaco
        val api = if (alvo == ESPACO_APARELHO) null else galeriaDe(alvo)
        if (api == null) {
            _estado.update { it.copy(galeria = EstadoDaGaleria.SEM_SERVIDOR) }
            return
        }
        _estado.update { it.copy(galeria = EstadoDaGaleria.CARREGANDO, erro = null) }
        carga = viewModelScope.launch {
            val resultado = runCatching {
                withContext(io) { if (api.disponivel()) api.listar() else null }
            }
            if (alvo != espaco) return@launch
            resultado.fold(
                onSuccess = { lista ->
                    if (lista == null) {
                        _estado.update { it.copy(galeria = EstadoDaGaleria.AUSENTE) }
                    } else {
                        _estado.update { it.copy(galeria = EstadoDaGaleria.DISPONIVEL, fundos = lista) }
                        conferirEscolhidos(api, lista)
                    }
                },
                onFailure = { e ->
                    _estado.update {
                        if (e == ErroDoServidor.Inacessivel || e == ErroDoServidor.CertificadoNaoConfiavel) {
                            it.copy(galeria = EstadoDaGaleria.INACESSIVEL)
                        } else {
                            it.copy(galeria = EstadoDaGaleria.INACESSIVEL, erro = mensagem(e))
                        }
                    }
                },
            )
        }
    }

    /** Desfaz o que sumiu da galeria e baixa o que falta no cache. */
    private suspend fun conferirEscolhidos(api: ApiDeFundos, lista: List<Fundo>) {
        val ids = lista.map { it.id }.toSet()
        val sumiram = _estado.value.escolhidos.filterValues { it !in ids }
        sumiram.keys.forEach { prefs.escolherFundo(espaco, it, null) }
        if (sumiram.isNotEmpty()) {
            _estado.update { it.copy(escolhidos = it.escolhidos - sumiram.keys, imagens = it.imagens - sumiram.keys) }
            _mensagens.trySend(FUNDO_SUMIU)
        }
        val alvo = espaco
        val faltam = _estado.value.escolhidos.filterKeys { it !in _estado.value.imagens }
        for ((a, id) in faltam) {
            val bytes = runCatching { withContext(io) { api.baixar(id).also { cache.guardar(alvo, id, it) } } }.getOrNull() ?: continue
            if (alvo == espaco) _estado.update { it.copy(imagens = it.imagens + (a to bytes)) }
        }
        withContext(io) { runCatching { cache.manterSo(alvo, _estado.value.escolhidos.values.toSet()) } }
    }

    fun carregarMiniatura(id: String) {
        if (id in _estado.value.miniaturas) return
        val api = galeriaDe(espaco) ?: return
        viewModelScope.launch {
            val bytes = runCatching { withContext(io) { api.baixar(id) } }.getOrNull() ?: return@launch
            _estado.update { it.copy(miniaturas = it.miniaturas + (id to bytes)) }
        }
    }

    fun aplicar(alvo: Alvo, fundo: Fundo) = acao { api ->
        val bytes = _estado.value.miniaturas[fundo.id] ?: withContext(io) { api.baixar(fundo.id) }
        guardarEscolha(alvo, fundo.id, bytes)
        _estado.update { it.copy(aviso = "${fundo.nome} aplicado como fundo do ${alvo.rotulo}.") }
    }

    private suspend fun guardarEscolha(alvo: Alvo, id: String, bytes: ByteArray) {
        val e = espaco
        withContext(io) { cache.guardar(e, id, bytes) }
        prefs.escolherFundo(e, alvo, id)
        _estado.update { it.copy(escolhidos = it.escolhidos + (alvo to id), imagens = it.imagens + (alvo to bytes)) }
        withContext(io) { runCatching { cache.manterSo(e, _estado.value.escolhidos.values.toSet()) } }
    }

    fun remover(alvo: Alvo) {
        prefs.escolherFundo(espaco, alvo, null)
        _estado.update { it.copy(escolhidos = it.escolhidos - alvo, imagens = it.imagens - alvo, aviso = null) }
        val e = espaco
        viewModelScope.launch(io) { runCatching { cache.manterSo(e, _estado.value.escolhidos.values.toSet()) } }
    }

    /** Lê no máximo 10 MB + 1 byte: acima do limite nada é enviado (A3). Como na web, a enviada vira o fundo da página. */
    fun enviar(nome: String, abrir: () -> InputStream?) = acao { api ->
        val bytes = withContext(io) {
            abrir()?.use { lerAte(it, ClienteFundos.LIMITE_DA_IMAGEM + 1) } ?: throw ErroDoServidor.ImagemInvalida
        }
        if (bytes.size > ClienteFundos.LIMITE_DA_IMAGEM) throw ErroDoServidor.ImagemGrandeDemais
        val novo = withContext(io) { api.enviar(nome, bytes) }
        val lista = withContext(io) { api.listar() }
        _estado.update { it.copy(fundos = lista, miniaturas = it.miniaturas + (novo.id to bytes)) }
        guardarEscolha(Alvo.PAGINA, novo.id, bytes)
        _estado.update { it.copy(aviso = "${novo.nome} enviado e aplicado neste dispositivo.") }
    }

    fun excluir(fundo: Fundo) = acao { api ->
        withContext(io) { api.excluir(fundo.id) }
        _estado.value.escolhidos.filterValues { it == fundo.id }.keys.forEach { remover(it) }
        val lista = withContext(io) { api.listar() }
        _estado.update { it.copy(fundos = lista, miniaturas = it.miniaturas - fundo.id, aviso = "${fundo.nome} excluído da galeria.") }
    }

    /** `readNBytes` só existe a partir do Android 13. */
    private fun lerAte(entrada: InputStream, limite: Int): ByteArray {
        val saida = java.io.ByteArrayOutputStream()
        val bloco = ByteArray(64 * 1024)
        while (saida.size() < limite) {
            val lidos = entrada.read(bloco, 0, minOf(bloco.size, limite - saida.size()))
            if (lidos < 0) break
            saida.write(bloco, 0, lidos)
        }
        return saida.toByteArray()
    }

    private fun acao(bloco: suspend (ApiDeFundos) -> Unit) {
        if (_estado.value.ocupado) return
        val api = galeriaDe(espaco) ?: return
        _estado.update { it.copy(ocupado = true, erro = null, aviso = null) }
        viewModelScope.launch {
            try {
                bloco(api)
            } catch (e: Exception) {
                _estado.update { it.copy(erro = mensagem(e)) }
            } finally {
                _estado.update { it.copy(ocupado = false) }
            }
        }
    }

    private fun mensagem(e: Throwable) =
        (e as? ErroDoServidor)?.message ?: "Não foi possível concluir a operação com os planos de fundo."

    companion object {
        const val FUNDO_SUMIU = "O plano de fundo salvo não está mais disponível."
    }
}
