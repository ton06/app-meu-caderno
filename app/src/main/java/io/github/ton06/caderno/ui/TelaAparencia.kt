package io.github.ton06.caderno.ui

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ton06.caderno.dominio.Alvo
import io.github.ton06.caderno.dominio.Tema
import io.github.ton06.caderno.rede.Fundo

private val TIPOS_DE_IMAGEM = arrayOf("image/png", "image/jpeg", "image/webp")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaAparencia(vm: AparenciaViewModel, contentPadding: PaddingValues) {
    val e by vm.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var paraExcluir by remember { mutableStateOf<Fundo?>(null) }
    val escolher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val nome = runCatching {
                contexto.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                    if (it.moveToFirst()) it.getString(0) else null
                }
            }.getOrNull() ?: "Plano de fundo"
            vm.enviar(nome) { contexto.contentResolver.openInputStream(uri) }
        }
    }
    val nomeDe = { alvo: Alvo -> e.escolhidos[alvo]?.let { id -> e.fundos.firstOrNull { it.id == id }?.nome ?: "Guardado no aparelho" } }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("Tema", style = MaterialTheme.typography.titleMedium) }
        item {
            FlowRow(
                Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 4,
            ) {
                Tema.entries.forEach { t -> Amostra(t, escolhida = e.tema == t) { vm.tema(t) } }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Papel de carta", style = MaterialTheme.typography.titleMedium)
                    Text(
                        when (e.tema.pauta) {
                            true -> "O ${e.tema.rotulo} é sempre pautado."
                            false -> "O ${e.tema.rotulo} não tem pauta."
                            null -> "Pauta e margem atrás do texto das notas."
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = e.tema.pauta ?: e.papelDeCarta, onCheckedChange = vm::papelDeCarta, enabled = e.tema.pauta == null,
                    modifier = Modifier.semantics { contentDescription = "Papel de carta" },
                )
            }
        }
        item { Text("Planos de fundo", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Alvo.entries.forEach { alvo ->
                    val nome = nomeDe(alvo)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Fundo ${alvo.de}: ${nome ?: "nenhum"}", modifier = Modifier.weight(1f))
                        if (nome != null) TextButton(onClick = { vm.remover(alvo) }) { Text("Remover") }
                    }
                }
            }
        }
        item {
            when (e.galeria) {
                EstadoDaGaleria.SEM_SERVIDOR -> Text("Conecte um servidor para usar os planos de fundo da galeria.")
                EstadoDaGaleria.CARREGANDO -> Text("Carregando a galeria…")
                EstadoDaGaleria.AUSENTE -> Text("Este servidor não oferece planos de fundo.")
                EstadoDaGaleria.INACESSIVEL -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Não foi possível abrir a galeria agora. Os fundos escolhidos continuam neste aparelho.")
                    OutlinedButton(onClick = vm::atualizarGaleria) { Text("Tentar de novo") }
                }
                EstadoDaGaleria.DISPONIVEL -> Button(onClick = { escolher.launch(TIPOS_DE_IMAGEM) }, enabled = !e.ocupado) {
                    Text(if (e.ocupado) "Aguarde…" else "Enviar imagem")
                }
            }
        }
        e.erro?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
        e.aviso?.let { item { Text(it) } }
        if (e.galeria == EstadoDaGaleria.DISPONIVEL) {
            if (e.fundos.isEmpty()) item { Text("A galeria ainda não tem imagens.") }
            items(e.fundos, key = { it.id }) { fundo ->
                LaunchedEffect(fundo.id) { vm.carregarMiniatura(fundo.id) }
                val miniatura = lembrarImagem(e.miniaturas[fundo.id], 320)
                Card {
                    Column {
                        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                            if (miniatura != null) {
                                Image(miniatura, contentDescription = fundo.nome, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            }
                        }
                        Column(Modifier.padding(12.dp)) {
                            Text(fundo.nome, style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Alvo.entries.forEach { alvo ->
                                    TextButton(onClick = { vm.aplicar(alvo, fundo) }, enabled = !e.ocupado) {
                                        Text(if (e.escolhidos[alvo] == fundo.id) "✓ ${alvo.em.replaceFirstChar(Char::uppercase)}" else "Usar ${alvo.em}")
                                    }
                                }
                                TextButton(onClick = { paraExcluir = fundo }, enabled = !e.ocupado) {
                                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    paraExcluir?.let { fundo ->
        AlertDialog(
            onDismissRequest = { paraExcluir = null },
            text = { Text("Excluir \"${fundo.nome}\" da galeria compartilhada? Ele some para todos os aparelhos.") },
            confirmButton = {
                TextButton(onClick = { vm.excluir(fundo); paraExcluir = null }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { paraExcluir = null }) { Text("Cancelar") } },
        )
    }
}

/** Fundo, menu e destaque do tema num círculo; Sistema mostra o Claro e o Escuro. */
@Composable
private fun Amostra(tema: Tema, escolhida: Boolean, aoEscolher: () -> Unit) {
    val borda = if (escolhida) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Column(
        Modifier.width(84.dp)
            .clip(MaterialTheme.shapes.medium)
            .selectable(escolhida, role = Role.RadioButton, onClick = aoEscolher)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(Modifier.size(48.dp).border(if (escolhida) 3.dp else 1.dp, borda, CircleShape).padding(5.dp).clip(CircleShape)) {
            val esquerda = cores(tema.efetivo(sistemaEscuro = false))
            val direita = cores(tema.efetivo(sistemaEscuro = true))
            val metade = Size(size.width / 2, size.height)
            drawRect(esquerda.surface, size = metade)
            drawRect(direita.surface, topLeft = Offset(metade.width, 0f), size = metade)
            drawRect(esquerda.primaryContainer, topLeft = Offset(0f, size.height * 0.62f), size = metade)
            drawRect(direita.primaryContainer, topLeft = Offset(metade.width, size.height * 0.62f), size = metade)
            drawCircle(esquerda.primary, radius = size.minDimension * 0.16f, center = Offset(size.width / 2, size.height * 0.4f))
        }
        Text(
            tema.rotulo,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (escolhida) FontWeight.Bold else null,
            textAlign = TextAlign.Center,
        )
    }
}
