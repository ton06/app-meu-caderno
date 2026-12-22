package io.github.ton06.caderno.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ton06.caderno.dominio.Calendario
import io.github.ton06.caderno.dominio.Nota
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val DIAS_DA_SEMANA = listOf("seg", "ter", "qua", "qui", "sex", "sáb", "dom")

@Composable
fun TelaCalendario(
    vm: NotasViewModel,
    cal: EstadoDoCalendario,
    agora: Long,
    contentPadding: PaddingValues,
    aoEditar: (Nota) -> Unit,
) {
    val carregadas by vm.todas.collectAsStateWithLifecycle()
    val notas = carregadas.orEmpty()
    val estado by vm.estado.collectAsStateWithLifecycle()
    val mes by cal.mes.collectAsStateWithLifecycle()
    val dia by cal.dia.collectAsStateWithLifecycle()
    var paraExcluir by remember { mutableStateOf<Nota?>(null) }
    val contagem = remember(notas) { Calendario.contagem(notas, cal.zona) }
    val doDia = remember(notas, dia, estado.busca) { Calendario.doDia(notas, dia, estado.busca, cal.zona) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedTextField(
                value = estado.busca, onValueChange = vm::buscar, placeholder = { Text("Buscar nas notas") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { cal.mover(-1) }, modifier = Modifier.semantics { contentDescription = "Mês anterior" }) { Text("‹") }
                Text(Calendario.tituloDoMes(mes), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                TextButton(onClick = { cal.mover(1) }, modifier = Modifier.semantics { contentDescription = "Próximo mês" }) { Text("›") }
                TextButton(onClick = cal::irParaHoje) { Text("Hoje") }
            }
        }
        item {
            Column {
                Row { DIAS_DA_SEMANA.forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall) } }
                Calendario.grade(mes).chunked(7).forEach { semana ->
                    Row {
                        semana.forEach { d ->
                            Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                                if (d != null) Celula(d, contagem[d] ?: 0, d == dia, cal.ehHoje(d)) { cal.selecionar(d) }
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Calendario.tituloDoDia(dia), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(Calendario.contagemTexto(doDia.size), style = MaterialTheme.typography.labelLarge)
            }
        }
        if (doDia.isEmpty()) {
            item { Text(Calendario.vazio(estado.busca), modifier = Modifier.padding(vertical = 16.dp)) }
        }
        items(doDia, key = { it.id }) { nota ->
            CartaoNota(
                nota = nota, agora = agora,
                aoFixar = { vm.fixar(nota) },
                aoEditar = { aoEditar(nota) },
                aoExcluir = { paraExcluir = nota },
                aoTocarTag = { vm.buscar("#$it") },
            )
        }
    }
    paraExcluir?.let { nota -> ConfirmarExclusao({ vm.excluir(nota) }) { paraExcluir = null } }
}

private val DATA_COMPLETA = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(io.github.ton06.caderno.dominio.Datas.PT_BR)

@Composable
private fun Celula(d: LocalDate, notas: Int, selecionado: Boolean, hoje: Boolean, aoTocar: () -> Unit) {
    val cores = MaterialTheme.colorScheme
    val descricao = DATA_COMPLETA.format(d) + if (notas > 0) ", ${Calendario.contagemTexto(notas)}" else ""
    Column(
        Modifier
            .fillMaxSize()
            .background(if (selecionado) cores.primaryContainer else cores.surface, CircleShape)
            .then(if (hoje) Modifier.border(1.dp, cores.primary, CircleShape) else Modifier)
            .clickable(onClick = aoTocar)
            .semantics { contentDescription = descricao; this.selected = selecionado }
            .testTag("dia-$d"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("${d.dayOfMonth}", fontWeight = if (hoje) FontWeight.Bold else null)
        if (notas > 0) Box(Modifier.size(5.dp).background(cores.primary, CircleShape))
    }
}
