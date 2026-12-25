package io.github.ton06.caderno.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import io.github.ton06.caderno.dominio.Tema
import org.junit.Assert.assertEquals
import org.junit.Test

/** C4 da funcionalidade 002: texto com contraste mínimo de 4,5:1 em todos os temas. */
class ContrasteTest {
    private fun contraste(a: Color, b: Color): Double {
        val (claro, escuro) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (claro + 0.05) / (escuro + 0.05)
    }

    /** Pares de texto e fundo que as telas usam. */
    private fun pares(c: ColorScheme, papel: Color): List<Triple<String, Color, Color>> {
        val fundos = listOf(
            "fundo" to c.surface, "cartão" to c.surfaceContainerLow, "menu" to c.surfaceContainer,
            "diálogo" to c.surfaceContainerHigh, "editor" to c.surfaceContainerHighest,
            "fixada" to c.secondaryContainer, "papel" to papel,
        )
        val textos = listOf("texto" to c.onSurface, "apoio" to c.onSurfaceVariant, "destaque" to c.primary)
        return fundos.flatMap { (f, fundo) ->
            textos.map { (t, texto) ->
                val nome = if (t == "apoio" && f == "menu") "barra não escolhida (apoio/menu)" else "$t/$f"
                Triple(nome, texto, fundo)
            }
        } + listOf(
            Triple("excluir/cartão", c.error, c.surfaceContainerLow),
            Triple("excluir/fixada", c.error, c.secondaryContainer),
            Triple("excluir/diálogo", c.error, c.surfaceContainerHigh),
            Triple("erro/fundo", c.error, c.surface),
            Triple("botão", c.onPrimary, c.primary),
            Triple("botão +", c.onPrimaryContainer, c.primaryContainer),
            Triple("dia escolhido", c.onSurface, c.primaryContainer),
            Triple("barra escolhida (conta)", c.onSecondaryContainer, c.secondaryContainer),
            Triple("aba escolhida", c.secondary, c.surfaceContainer),
            Triple("código", c.onSurfaceVariant, c.surfaceVariant),
            Triple("aviso", c.inverseOnSurface, c.inverseSurface),
        )
    }

    @Test
    fun textoLegivelEmTodosOsTemas() {
        val ruins = (Tema.entries - Tema.SISTEMA).flatMap { tema ->
            pares(cores(tema), carta(tema).papel)
                .map { (nome, texto, fundo) -> "${tema.rotulo} $nome" to contraste(texto, fundo) }
                .filter { it.second < 4.5 }
        }
        assertEquals("", ruins.joinToString("\n") { (par, valor) -> "$par %.2f".format(valor) })
    }
}
