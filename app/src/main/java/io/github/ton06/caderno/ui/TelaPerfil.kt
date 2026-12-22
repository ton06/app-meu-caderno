package io.github.ton06.caderno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ton06.caderno.dominio.Armazem
import io.github.ton06.caderno.dominio.Avaliada
import io.github.ton06.caderno.dominio.Datas
import io.github.ton06.caderno.dominio.Gamificacao
import io.github.ton06.caderno.dominio.Metrica
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId

private val numero = NumberFormat.getIntegerInstance(Datas.PT_BR)
private fun n(v: Int) = numero.format(v)

private fun unidade(m: Metrica, quantidade: Int): String {
    val (uma, varias) = when (m) {
        Metrica.NOTAS -> "nota" to "notas"
        Metrica.PALAVRAS -> "palavra" to "palavras"
        else -> "dia" to "dias"
    }
    return if (quantidade == 1) uma else varias
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaPerfil(
    vm: NotasViewModel,
    nome: String,
    armazem: Armazem,
    relogio: () -> Long,
    contentPadding: PaddingValues,
    aoAbrirAparencia: (() -> Unit)? = null,
    zona: ZoneId = ZoneId.systemDefault(),
) {
    val carregadas by vm.todas.collectAsStateWithLifecycle()
    // Sem as notas ainda, a primeira abertura contaria tudo como "nova" depois.
    val notas = carregadas ?: return
    val hoje = Instant.ofEpochMilli(relogio()).atZone(zona).toLocalDate()
    val resumo = remember(notas, hoje) { Gamificacao.resumir(notas, Gamificacao.lerPresenca(armazem), hoje, zona) }
    var novas by remember { mutableStateOf(emptySet<String>()) }
    // Como `renderProfile` da web: ao abrir, marca as vistas e anuncia as novas.
    LaunchedEffect(resumo.desbloqueadas.size) {
        val frescas = Gamificacao.novasConquistas(armazem, resumo.desbloqueadas.map { it.conquista.id })
        if (frescas.isNotEmpty()) {
            novas = novas + frescas
            val nomes = resumo.desbloqueadas.filter { it.conquista.id in frescas }.map { "${it.conquista.icone} ${it.conquista.titulo}" }
            vm.avisar(
                if (frescas.size == 1) "Nova conquista: ${nomes.first()}! +1 estrela 🌟"
                else "${frescas.size} novas conquistas! +${frescas.size} estrelas 🌟",
            )
        }
    }
    val nivel = resumo.nivel
    val e = resumo.estatisticas
    val estatisticas = listOf(
        e.notas to "notas", e.palavras to "palavras", e.diasComEscrita to "dias com escrita",
        e.sequenciaEscrita to "dias seguidos escrevendo", e.melhorEscrita to "melhor sequência de escrita",
        e.sequenciaPresenca to "dias seguidos de presença",
    )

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(56.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(nome.firstOrNull()?.uppercase() ?: "C", style = MaterialTheme.typography.titleLarge)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(nome, style = MaterialTheme.typography.titleMedium)
                    Text("Nível ${nivel.numero} · ${nivel.titulo}", style = MaterialTheme.typography.bodyMedium)
                }
                aoAbrirAparencia?.let { OutlinedButton(onClick = it) { Text("Aparência") } }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🌟 ${nivel.estrelas} de ${resumo.total}", style = MaterialTheme.typography.titleLarge)
                    LinearProgressIndicator(progress = { nivel.progresso.toFloat() }, modifier = Modifier.fillMaxWidth())
                    if (nivel.proximo != null) {
                        Text("Próximo nível: ${nivel.proximo.titulo}")
                        Text(if (nivel.faltamEstrelas == 1) "Falta 1 estrela" else "Faltam ${nivel.faltamEstrelas} estrelas", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Nível máximo alcançado")
                        Text("Todas as estrelas são suas.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                estatisticas.forEach { (valor, rotulo) ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(n(valor), style = MaterialTheme.typography.titleMedium)
                            Text(rotulo, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        item { Titulo("Próximas conquistas", if (resumo.proximas.isEmpty()) "" else "${resumo.proximas.size}") }
        if (resumo.proximas.isEmpty()) item { Text("Você desbloqueou todas as conquistas.") }
        items(resumo.proximas, key = { "p-" + it.conquista.id }) { CartaoConquista(it, nova = false) }
        item { Titulo("Desbloqueadas", "${resumo.desbloqueadas.size} de ${resumo.total}") }
        if (resumo.desbloqueadas.isEmpty()) item { Text("Escreva sua primeira nota para ganhar a primeira estrela.") }
        items(resumo.desbloqueadas, key = { "d-" + it.conquista.id }) { CartaoConquista(it, nova = it.conquista.id in novas) }
    }
}

@Composable
private fun Titulo(texto: String, contagem: String) {
    Row(Modifier.padding(top = 8.dp)) {
        Text(texto, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text(contagem, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CartaoConquista(a: Avaliada, nova: Boolean) {
    val c = a.conquista
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (a.desbloqueada) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(c.icone, style = MaterialTheme.typography.headlineSmall)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(c.titulo + if (nova) " · nova" else "", style = MaterialTheme.typography.titleSmall)
                Text(c.descricao, style = MaterialTheme.typography.bodySmall)
                if (a.desbloqueada) {
                    Text("🌟 +1 estrela", style = MaterialTheme.typography.labelSmall)
                } else {
                    LinearProgressIndicator(progress = { a.progresso.toFloat() }, modifier = Modifier.fillMaxWidth())
                    Text("${n(a.valor)} de ${n(c.meta)} · faltam ${n(a.faltam)} ${unidade(c.metrica, a.faltam)}", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
