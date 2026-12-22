package io.github.ton06.caderno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ton06.caderno.dominio.Filtro
import io.github.ton06.caderno.dominio.Nota

/** Lista, busca, filtros e editor juntos numa tela só; puxar atualiza quando há servidor. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaNotas(
    vm: NotasViewModel,
    agora: Long,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    focoDaBusca: FocusRequester = remember { FocusRequester() },
    atualizando: Boolean = false,
    aoAtualizar: (() -> Unit)? = null,
) {
    if (aoAtualizar == null) {
        ListaDeNotas(vm, agora, modifier, contentPadding, focoDaBusca)
    } else {
        PullToRefreshBox(isRefreshing = atualizando, onRefresh = aoAtualizar, modifier = modifier.padding(top = contentPadding.calculateTopPadding())) {
            ListaDeNotas(vm, agora, Modifier, PaddingValues(bottom = contentPadding.calculateBottomPadding()), focoDaBusca)
        }
    }
}

@Composable
private fun ListaDeNotas(
    vm: NotasViewModel,
    agora: Long,
    modifier: Modifier,
    contentPadding: PaddingValues,
    focoDaBusca: FocusRequester,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val editor by vm.editor.collectAsStateWithLifecycle()
    var paraExcluir by remember { mutableStateOf<Nota?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "editor") {
            Editor(
                estado = editor,
                aoAbrir = { vm.abrirEditor() },
                aoDigitar = vm::digitar,
                aoGuardar = vm::guardar,
                aoCancelar = vm::fecharEditor,
                aoAlternarBarra = vm::alternarBarra,
                aoFormatar = vm::formatar,
            )
        }
        item(key = "busca") {
            OutlinedTextField(
                value = estado.busca,
                onValueChange = vm::buscar,
                placeholder = { Text("Buscar nas notas") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().focusRequester(focoDaBusca),
            )
        }
        item(key = "filtros") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(estado.filtro == Filtro.TODAS, { vm.filtrar(Filtro.TODAS) }, label = { Text("Todas") })
                FilterChip(estado.filtro == Filtro.FIXADAS, { vm.filtrar(Filtro.FIXADAS) }, label = { Text("Fixadas") })
            }
        }
        item(key = "titulo") {
            Row {
                Text(
                    when {
                        estado.filtro == Filtro.FIXADAS -> "Notas fixadas"
                        estado.busca.isNotBlank() -> "Resultados da busca"
                        else -> "Suas notas"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                if (estado.notas.isNotEmpty()) Text("${estado.notas.size}", style = MaterialTheme.typography.labelLarge)
            }
        }
        if (estado.carregado && estado.notas.isEmpty()) {
            item(key = "vazio") { EstadoVazio(estado) { vm.abrirEditor() } }
        }
        items(estado.notas, key = { it.id }) { nota ->
            CartaoNota(
                nota = nota,
                agora = agora,
                aoFixar = { vm.fixar(nota) },
                aoEditar = { vm.abrirEditor(nota) },
                aoExcluir = { paraExcluir = nota },
                aoTocarTag = { vm.buscar("#$it") },
                modifier = Modifier.animateItem(),
            )
        }
    }

    paraExcluir?.let { nota -> ConfirmarExclusao({ vm.excluir(nota) }) { paraExcluir = null } }
}

@Composable
fun ConfirmarExclusao(aoExcluir: () -> Unit, aoFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = aoFechar,
        text = { Text("Excluir esta nota? Esta ação não pode ser desfeita.") },
        confirmButton = {
            TextButton(onClick = { aoExcluir(); aoFechar() }) {
                Text("Excluir", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } },
    )
}

@Composable
private fun EstadoVazio(estado: EstadoNotas, aoCriar: () -> Unit) {
    val (titulo, texto, criar) = when {
        estado.busca.isNotBlank() -> Triple("Nenhuma nota encontrada.", "Tente outra palavra ou confira a escrita.", false)
        estado.filtro == Filtro.FIXADAS ->
            Triple("Ainda não há notas fixadas.", "Fixe uma nota para encontrá-la mais rápido por aqui.", false)
        else -> Triple("Seu caderno começa aqui.", "Guarde uma ideia, uma lembrança ou algo para fazer depois.", true)
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 32.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text(texto, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
        if (criar) {
            TextButton(onClick = aoCriar, modifier = Modifier.fillMaxWidth()) { Text("Escrever a primeira nota") }
        }
    }
}

/** Mostra as mensagens do ViewModel como snackbar. */
suspend fun mostrarMensagens(vm: NotasViewModel, snackbar: SnackbarHostState) {
    vm.mensagens.collect { snackbar.showSnackbar(it) }
}
