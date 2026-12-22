package io.github.ton06.caderno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.ton06.caderno.dominio.Bloco
import io.github.ton06.caderno.dominio.Linha
import io.github.ton06.caderno.dominio.Markdown

@Composable
fun TextoMarkdown(conteudo: String, modifier: Modifier = Modifier) {
    val blocos = remember(conteudo) { Markdown.analisar(conteudo) }
    val corLink = MaterialTheme.colorScheme.primary
    val estiloLink = remember(corLink) {
        TextLinkStyles(SpanStyle(color = corLink, textDecoration = TextDecoration.Underline))
    }
    fun texto(linhas: List<Linha>) = anotado(linhas, estiloLink)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (bloco in blocos) {
            when (bloco) {
                is Bloco.Paragrafo -> Text(texto(bloco.linhas), style = MaterialTheme.typography.bodyLarge)
                is Bloco.Titulo -> Text(
                    texto(listOf(bloco.texto)),
                    style = when (bloco.nivel) {
                        1 -> MaterialTheme.typography.titleLarge
                        2 -> MaterialTheme.typography.titleMedium
                        else -> MaterialTheme.typography.titleSmall
                    },
                    fontWeight = FontWeight.SemiBold,
                )
                is Bloco.Citacao -> Row(Modifier.height(IntrinsicSize.Min)) {
                    Surface(color = MaterialTheme.colorScheme.outline, modifier = Modifier.width(3.dp).fillMaxHeight()) {}
                    Text(
                        texto(bloco.linhas),
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
                is Bloco.Lista -> Column {
                    bloco.itens.forEachIndexed { i, item ->
                        Row {
                            Text(if (bloco.ordenada) "${i + 1}. " else "• ", style = MaterialTheme.typography.bodyLarge)
                            Text(texto(listOf(item)), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                is Bloco.Codigo -> Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SelectionContainer {
                        Text(bloco.texto, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(10.dp))
                    }
                }
                Bloco.Regra -> HorizontalDivider()
            }
        }
    }
}

private fun anotado(linhas: List<Linha>, estiloLink: TextLinkStyles): AnnotatedString = buildAnnotatedString {
    linhas.forEachIndexed { i, linha ->
        if (i > 0) append("\n")
        for (t in linha) {
            val estilo = SpanStyle(
                fontWeight = if (t.negrito) FontWeight.Bold else null,
                fontStyle = if (t.italico) FontStyle.Italic else null,
                fontFamily = if (t.codigo) FontFamily.Monospace else null,
            )
            if (t.url != null) {
                withLink(LinkAnnotation.Url(t.url, estiloLink)) { withStyle(estilo) { append(t.texto) } }
            } else {
                withStyle(estilo) { append(t.texto) }
            }
        }
    }
}
