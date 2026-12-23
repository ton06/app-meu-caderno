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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import io.github.ton06.caderno.dominio.Nota

/**
 * Lista, busca e editor juntos numa tela só; puxar atualiza quando há servidor.
 * Com [aoEditarFixada] é a aba Fixadas: só as fixadas, e o editor abre em Notas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaNotas(
    vm: NotasViewModel,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    focoDaBusca: FocusRequester = remember { FocusRequester() },
    atualizando: Boolean = false,
    aoAtualizar: (() -> Unit)? = null,
    aoEditarFixada: ((Nota) -> Unit)? = null,
) {
    if (aoAtualizar == null) {
        ListaDeNotas(vm, modifier, contentPadding, focoDaBusca, aoEditarFixada)
    } else {
        PullToRefreshBox(isRefreshing = atualizando, onRefresh = aoAtualizar, modifier = modifier.padding(top = contentPadding.calculateTopPadding())) {
            ListaDeNotas(vm, Modifier, PaddingValues(bottom = contentPadding.calculateBottomPadding()), focoDaBusca, aoEditarFixada)
        }
    }
}

@Composable
private fun ListaDeNotas(
    vm: NotasViewModel,
    modifier: Modifier,
    contentPadding: PaddingValues,
    focoDaBusca: FocusRequester,
    aoEditarFixada: ((Nota) -> Unit)?,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val editor by vm.editor.collectAsStateWithLifecycle()
    var paraExcluir by remember { mutableStateOf<Nota?>(null) }
    val soFixadas = aoEditarFixada != null
    val notas = if (soFixadas) estado.notas.filter { it.fixada } else estado.notas
    val lista = rememberLazyListState()
    // A lista guarda a posição pelo item visível: sem rolar, o editor nasceria acima da tela.
    LaunchedEffect(editor.aberto, editor.editando?.id) { if (editor.aberto && !soFixadas) lista.scrollToItem(0) }

    LazyColumn(
        state = lista,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + if (soFixadas) 24.dp else 88.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (editor.aberto && !soFixadas) {
            item(key = "editor") {
                Editor(
                    estado = editor,
                    aoDigitar = vm::digitar,
                    aoGuardar = vm::guardar,
                    aoCancelar = vm::fecharEditor,
                    aoAlternarBarra = vm::alternarBarra,
                    aoFormatar = vm::formatar,
                )
            }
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
        item(key = "titulo") {
            Row {
                Text(
                    when {
                        soFixadas -> "Notas fixadas"
                        estado.busca.isNotBlank() -> "Resultados da busca"
                        else -> "Suas notas"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                if (notas.isNotEmpty()) Text("${notas.size}", style = MaterialTheme.typography.labelLarge)
            }
        }
        if (estado.carregado && notas.isEmpty()) {
            item(key = "vazio") { EstadoVazio(estado.busca, soFixadas) { vm.abrirEditor() } }
        }
        items(notas, key = { it.id }) { nota ->
            CartaoNota(
                nota = nota,
                aoFixar = { vm.fixar(nota) },
                aoEditar = { if (aoEditarFixada != null) aoEditarFixada(nota) else vm.abrirEditor(nota) },
                aoExcluir = { paraExcluir = nota },
                aoTocarTag = { vm.buscar("#$it") },
                modifier = Modifier.animateItem(),
            )
        }
    }

    paraExcluir?.let { nota -> ConfirmarExclusao({ vm.excluir(nota) }) { paraExcluir = null } }
    if (editor.troca != null && !soFixadas) ConfirmarDescarte(vm::descartarETrocar, vm::continuarEscrevendo)
}

@Composable
private fun ConfirmarDescarte(aoDescartar: () -> Unit, aoContinuar: () -> Unit) {
    AlertDialog(
        onDismissRequest = aoContinuar,
        text = { Text(PERGUNTA_DE_DESCARTE) },
        confirmButton = {
            TextButton(onClick = aoDescartar) { Text("Descartar", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = aoContinuar) { Text("Continuar escrevendo") } },
    )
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
private fun EstadoVazio(busca: String, soFixadas: Boolean, aoCriar: () -> Unit) {
    val (titulo, texto, criar) = when {
        busca.isNotBlank() -> Triple("Nenhuma nota encontrada.", "Tente outra palavra ou confira a escrita.", false)
        soFixadas -> Triple("Ainda não há notas fixadas.", "Fixe uma nota para encontrá-la mais rápido por aqui.", false)
        else -> Triple("Seu diário começa aqui.", "Guarde uma ideia, uma lembrança ou algo para fazer depois.", true)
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
