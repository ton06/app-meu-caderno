package io.github.ton06.caderno.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.ton06.caderno.dominio.Formato

const val FRASE_DO_EDITOR = "No que você está pensando?"

/**
 * Editor no topo da lista (pedido de "deixar tudo juntinho"): recolhido numa
 * linha; aberto, com o cabeçalho numa linha só para sobrar folha.
 */
@Composable
fun Editor(
    estado: EstadoEditor,
    aoAbrir: () -> Unit,
    aoDigitar: (TextFieldValue) -> Unit,
    aoGuardar: () -> Unit,
    aoCancelar: () -> Unit,
    aoAlternarBarra: () -> Unit,
    aoFormatar: (Formato) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!estado.aberto) {
        OutlinedCard(onClick = aoAbrir, modifier = modifier.fillMaxWidth()) {
            Text(
                FRASE_DO_EDITOR,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
        return
    }
    val foco = remember { FocusRequester() }
    Card(modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, end = 8.dp)) {
                Text(
                    if (estado.editando != null) "Editar nota" else "Nova nota",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = aoAlternarBarra,
                    modifier = Modifier.semantics {
                        contentDescription = if (estado.barraAberta) "Ocultar formatação" else "Mostrar formatação"
                    },
                ) { Text(if (estado.barraAberta) "Aa ▴" else "Aa ▾") }
                TextButton(onClick = aoCancelar) { Text("Cancelar") }
                Button(onClick = aoGuardar, enabled = estado.texto.text.isNotBlank()) {
                    Text(if (estado.editando != null) "Salvar alterações" else "Guardar")
                }
            }
            if (estado.barraAberta) BarraDeFormatacao(aoFormatar)
            Folha(imagem = LocalVisual.current.fundoEditor) {
            TextField(
                value = estado.texto,
                onValueChange = aoDigitar,
                placeholder = { Text(FRASE_DO_EDITOR) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp).focusRequester(foco).testTag("editor")
                    .onPreviewKeyEvent { evento -> atalhoDoEditor(evento, aoFormatar, aoGuardar) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                ),
            )
            }
        }
    }
    LaunchedEffect(estado.editando?.id) { foco.requestFocus() }
}
