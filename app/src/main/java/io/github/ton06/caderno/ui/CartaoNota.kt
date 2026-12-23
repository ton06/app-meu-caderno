package io.github.ton06.caderno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.ton06.caderno.dominio.Datas
import io.github.ton06.caderno.dominio.Nota
import io.github.ton06.caderno.dominio.Tags

const val ALFINETE = "📌"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartaoNota(
    nota: Nota,
    aoFixar: () -> Unit,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit,
    aoTocarTag: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (nota.fixada) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    Datas.formatar(nota.criadaEm),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = aoFixar,
                    modifier = Modifier.semantics {
                        contentDescription = if (nota.fixada) "Desafixar nota" else "Fixar nota"
                    },
                ) { Text(if (nota.fixada) "$ALFINETE Fixada" else "＋ Fixar") }
            }
            Folha(Modifier.fillMaxWidth().padding(end = 8.dp)) { TextoMarkdown(nota.conteudo) }
            val tags = Tags.de(nota.conteudo)
            if (tags.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                    tags.forEach { tag -> AssistChip(onClick = { aoTocarTag(tag) }, label = { Text("#$tag") }) }
                }
            }
            Row {
                Spacer(Modifier.weight(1f))
                TextButton(onClick = aoEditar) { Text("Editar") }
                TextButton(onClick = aoExcluir) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
