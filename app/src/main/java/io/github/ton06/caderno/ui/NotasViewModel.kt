package io.github.ton06.caderno.ui

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.Filtro
import io.github.ton06.caderno.dominio.Formatacao
import io.github.ton06.caderno.dominio.Formato
import io.github.ton06.caderno.dominio.LIMITE_DA_NOTA
import io.github.ton06.caderno.dominio.Lista
import io.github.ton06.caderno.dominio.Nota
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoEditor(
    val aberto: Boolean = false,
    val editando: Nota? = null,
    val texto: TextFieldValue = TextFieldValue(""),
    val barraAberta: Boolean = false,
)

data class EstadoNotas(
    val notas: List<Nota> = emptyList(),
    val filtro: Filtro = Filtro.TODAS,
    val busca: String = "",
    val carregado: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class NotasViewModel(
    private val repo: RepositorioDeNotas,
    espaco: StateFlow<String>,
) : ViewModel() {
    private val espacoAtivo = espaco
    private val filtro = MutableStateFlow(Filtro.TODAS)
    private val busca = MutableStateFlow("")
    private val avisos = Channel<String>(Channel.BUFFERED)
    val mensagens = avisos.receiveAsFlow()

    val editor = MutableStateFlow(EstadoEditor())

    val estado: StateFlow<EstadoNotas> = combine(
        espacoAtivo.flatMapLatest { repo.notas(it) }, filtro, busca,
    ) { notas, f, b -> EstadoNotas(Lista.filtrar(notas, f, b), f, b, carregado = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoNotas())

    /** Todas as notas visíveis do espaço, para o calendário e o perfil; `null` até o banco responder. */
    val todas: StateFlow<List<Nota>?> = espacoAtivo.flatMapLatest { repo.notas(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val pendentes: StateFlow<Int> = espacoAtivo.flatMapLatest { repo.pendentes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun filtrar(novo: Filtro) { filtro.value = novo }
    fun buscar(texto: String) { busca.value = texto }

    fun abrirEditor(nota: Nota? = null) {
        val texto = nota?.conteudo.orEmpty()
        editor.value = EstadoEditor(true, nota, TextFieldValue(texto))
    }

    /** Como o `maxlength` da web: a mudança que passa do limite é recusada. */
    fun digitar(valor: TextFieldValue) {
        if (valor.text.length > LIMITE_DA_NOTA && valor.text.length > editor.value.texto.text.length) return
        editor.update { it.copy(texto = valor) }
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
    }

    fun fecharEditor() { editor.value = EstadoEditor() }

    private var salvando = false

    /** Um toque duplo em Guardar não cria a nota duas vezes. */
    fun guardar() {
        val atual = editor.value
        if (atual.texto.text.isBlank() || salvando) return
        salvando = true
        viewModelScope.launch {
            val espaco = espacoAtivo.value
            val ok = atual.editando?.let { repo.editar(espaco, it.id, atual.texto.text) }
                ?: (repo.criar(espaco, atual.texto.text) != null)
            if (ok) {
                fecharEditor()
                avisos.send(if (atual.editando != null) "Nota atualizada." else "Nota guardada.")
            }
        }.invokeOnCompletion { salvando = false }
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
