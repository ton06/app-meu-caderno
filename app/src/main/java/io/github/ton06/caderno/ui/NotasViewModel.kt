package io.github.ton06.caderno.ui

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ton06.caderno.dados.Edicao
import io.github.ton06.caderno.dados.Rascunho
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Formatacao
import io.github.ton06.caderno.dominio.Formato
import io.github.ton06.caderno.dominio.LIMITE_DA_NOTA
import io.github.ton06.caderno.dominio.Lista
import io.github.ton06.caderno.dominio.Nota
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class EstadoEditor(
    val aberto: Boolean = false,
    val editando: Nota? = null,
    val texto: TextFieldValue = TextFieldValue(""),
    val barraAberta: Boolean = false,
    /** Pedido de abrir outra nota, à espera de a pessoa aceitar descartar o texto. */
    val troca: Troca? = null,
    val espaco: String = ESPACO_APARELHO,
    val restaurando: Boolean = false,
    val guardando: Boolean = false,
) {
    val naoGuardado get() = aberto && texto.text != editando?.conteudo.orEmpty()
}

/** Nota pedida enquanto o editor tem texto não guardado; nula para uma nova nota. */
data class Troca(val nota: Nota?)

data class EstadoNotas(
    val notas: List<Nota> = emptyList(),
    val busca: String = "",
    val carregado: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class NotasViewModel(
    private val repo: RepositorioDeNotas,
    espaco: StateFlow<String>,
) : ViewModel() {
    private val espacoAtivo = espaco
    private val busca = MutableStateFlow("")
    private val avisos = Channel<String>(Channel.BUFFERED)
    val mensagens = avisos.receiveAsFlow()

    val editor = MutableStateFlow(EstadoEditor(espaco = espacoAtivo.value, restaurando = true))

    private val trava = Mutex()
    private var gravacao: Job? = null
    private var falhaAvisada = false

    init {
        viewModelScope.launch {
            var anterior: String? = null
            espacoAtivo.collect { novo ->
                val velho = anterior
                if (novo == velho) return@collect
                anterior = novo
                if (velho == null) restaurar(novo) else trocarEspaco(velho, novo)
            }
        }
    }

    val estado: StateFlow<EstadoNotas> = combine(
        espacoAtivo.flatMapLatest { repo.notas(it) }, busca,
    ) { notas, b -> EstadoNotas(Lista.filtrar(notas, b), b, carregado = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoNotas())

    /** Todas as notas visíveis do espaço, para o calendário e o perfil; `null` até o banco responder. */
    val todas: StateFlow<List<Nota>?> = espacoAtivo.flatMapLatest { repo.notas(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val pendentes: StateFlow<Int> = espacoAtivo.flatMapLatest { repo.pendentes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private suspend fun restaurar(espaco: String) {
        editor.value = EstadoEditor(espaco = espaco, restaurando = true)
        val r = repo.rascunho(espaco)
        if (r == null) {
            editor.value = EstadoEditor(espaco = espaco)
            return
        }
        editor.value = EstadoEditor(
            aberto = true,
            editando = r.editando,
            texto = TextFieldValue(r.texto, TextRange(r.texto.length)),
            barraAberta = false,
            espaco = espaco,
        )
        if (r.originalExcluida) avisar("A nota original foi excluída; o texto voltou como nota nova.")
    }

    private suspend fun trocarEspaco(anterior: String, novo: String) {
        gravacao?.cancel()
        val atual = editor.value
        if (atual.espaco == anterior && !atual.restaurando) {
            if (gravarRascunho()) {
                avisar("O texto não guardado ficou como rascunho no espaço anterior.")
            }
        }
        restaurar(novo)
    }

    fun buscar(texto: String) { busca.value = texto }

    /** Texto não guardado nunca some sem a pessoa confirmar em [descartarETrocar]. */
    fun abrirEditor(nota: Nota? = null) {
        if (editor.value.restaurando) {
            viewModelScope.launch {
                editor.first { !it.restaurando }
                abrirEditor(nota)
            }
            return
        }
        val atual = editor.value
        when {
            !atual.naoGuardado -> abrir(nota)
            nota == null || nota.id != atual.editando?.id -> editor.value = atual.copy(troca = Troca(nota))
        }
    }

    fun descartarETrocar() {
        val atual = editor.value
        val pedido = atual.troca ?: return
        gravacao?.cancel()
        abrir(pedido.nota)
        viewModelScope.launch { apagarRascunho(atual.espaco) }
    }

    fun continuarEscrevendo() = editor.update { it.copy(troca = null) }

    private fun abrir(nota: Nota?) {
        editor.value = EstadoEditor(
            aberto = true,
            editando = nota,
            texto = TextFieldValue(nota?.conteudo.orEmpty()),
            espaco = editor.value.espaco,
        )
    }

    /** Como o `maxlength` da web: a mudança que passa do limite é recusada. */
    fun digitar(valor: TextFieldValue) {
        if (valor.text.length > LIMITE_DA_NOTA && valor.text.length > editor.value.texto.text.length) return
        editor.update { it.copy(texto = valor) }
        agendarGravacao()
    }

    fun alternarBarra() = editor.update { it.copy(barraAberta = !it.barraAberta) }

    fun formatar(formato: Formato) {
        val atual = editor.value.texto
        val edicao = Formatacao.aplicar(formato, atual.text, atual.selection.min, atual.selection.max)
        if (edicao == null) {
            avisar("A nota atingiu o limite de caracteres.")
            return
        }
        editor.update { it.copy(texto = TextFieldValue(edicao.texto, TextRange(edicao.inicio, edicao.fim))) }
        agendarGravacao()
    }

    private fun agendarGravacao() {
        gravacao?.cancel()
        gravacao = viewModelScope.launch {
            delay(500)
            gravarRascunho()
        }
    }

    /** Grava o rascunho do estado atual do editor; nulo apaga. */
    suspend fun preservarAgora() { gravarRascunho() }

    /** Devolve `true` se havia texto não guardado e ele foi gravado como rascunho. */
    private suspend fun gravarRascunho(): Boolean = withContext(Dispatchers.IO) {
        trava.withLock {
            val atual = editor.value
            if (atual.restaurando || atual.guardando) return@withLock false
            try {
                if (!atual.naoGuardado) {
                    repo.preservar(atual.espaco, null)
                    falhaAvisada = false
                    false
                } else {
                    repo.preservar(atual.espaco, Rascunho(atual.texto.text, atual.editando))
                    falhaAvisada = false
                    true
                }
            } catch (_: android.database.SQLException) {
                avisarFalhaDoRascunho()
                false
            }
        }
    }

    private fun avisarFalhaDoRascunho() {
        if (falhaAvisada) return
        falhaAvisada = true
        avisar("Não foi possível preservar o rascunho neste aparelho.")
    }

    fun fecharEditor() {
        val atual = editor.value
        if (atual.restaurando) return
        gravacao?.cancel()
        editor.value = EstadoEditor(espaco = atual.espaco)
        viewModelScope.launch { apagarRascunho(atual.espaco) }
    }

    private suspend fun apagarRascunho(espaco: String) {
        withContext(Dispatchers.IO) {
            trava.withLock {
                try {
                    repo.preservar(espaco, null)
                    falhaAvisada = false
                } catch (_: android.database.SQLException) {
                    avisarFalhaDoRascunho()
                }
            }
        }
    }

    private fun EstadoEditor.mesmaOrigem(origem: EstadoEditor) =
        aberto && espaco == origem.espaco && editando?.id == origem.editando?.id

    /** Um toque duplo em Guardar não cria a nota duas vezes. */
    fun guardar() {
        val atual = editor.value
        if (atual.texto.text.isBlank() || atual.guardando) return
        gravacao?.cancel()
        val origem = atual
        viewModelScope.launch {
            var aviso: String? = null
            withContext(Dispatchers.IO) {
                trava.withLock {
                    val estado = editor.value
                    if (estado.restaurando || estado.guardando || !estado.mesmaOrigem(origem)) return@withLock
                    editor.update { it.copy(guardando = true) }
                    aviso = try {
                        if (origem.editando != null) {
                            when (repo.editar(origem.espaco, origem.editando.id, origem.texto.text, base = origem.editando.conteudo)) {
                                Edicao.ATUALIZADA -> "Nota atualizada."
                                Edicao.COM_COPIA ->
                                    "Nota atualizada. A outra versão virou uma cópia com #cópia-em-conflito."
                                Edicao.NOTA_NOVA -> "A nota original foi excluída; o texto virou uma nota nova."
                                null -> null
                            }
                        } else {
                            if (repo.criar(origem.espaco, origem.texto.text) != null) "Nota guardada." else null
                        }
                    } catch (_: android.database.SQLException) {
                        null
                    }
                    if (aviso == null) editor.update { it.copy(guardando = false) }
                }
            }
            val texto = aviso
            if (texto != null) {
                val agoraEditor = editor.value
                if (agoraEditor.mesmaOrigem(origem)) {
                    editor.value = EstadoEditor(espaco = origem.espaco)
                }
                avisos.send(texto)
            }
        }
    }

    fun fixar(nota: Nota) = viewModelScope.launch {
        if (repo.fixar(espacoAtivo.value, nota.id, !nota.fixada)) {
            avisos.send(if (nota.fixada) "Nota desafixada." else "Nota fixada.")
        }
    }

    fun excluir(nota: Nota) = viewModelScope.launch {
        repo.excluir(espacoAtivo.value, nota.id)
        if (editor.value.editando?.id == nota.id) fecharEditor()
        avisos.send("Nota excluída.")
    }

    fun avisar(texto: String) = viewModelScope.launch { avisos.send(texto) }
}
