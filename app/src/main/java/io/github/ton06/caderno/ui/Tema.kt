package io.github.ton06.caderno.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

// Cores das variáveis de `home-lab/memos-web/styles.css` (sabatina 08, P2).
private val Claro = lightColorScheme(
    primary = Color(0xFF2F725C), onPrimary = Color(0xFFFFFEFA),
    primaryContainer = Color(0xFFE6EFE7), onPrimaryContainer = Color(0xFF245C49),
    secondaryContainer = Color(0xFFDCE8C8), onSecondaryContainer = Color(0xFF263B34),
    background = Color(0xFFF5F4EF), onBackground = Color(0xFF263B34),
    surface = Color(0xFFF5F4EF), onSurface = Color(0xFF263B34), onSurfaceVariant = Color(0xFF78827B),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFEFA),
    surfaceContainer = Color(0xFFEEEFE8), surfaceContainerHigh = Color(0xFFE9EEE7), surfaceContainerHighest = Color(0xFFE6E5DC),
    outline = Color(0xFFA0A49B), outlineVariant = Color(0xFFE6E5DC),
    error = Color(0xFFB94A48), errorContainer = Color(0xFFFBEFED),
    inverseSurface = Color(0xFF263B34), inverseOnSurface = Color(0xFFFFFEFA),
)

private val Escuro = darkColorScheme(
    primary = Color(0xFF8AB4F8), onPrimary = Color(0xFF111B2B),
    primaryContainer = Color(0xFF263751), onPrimaryContainer = Color(0xFFE4ECF7),
    secondaryContainer = Color(0xFF2B3A52), onSecondaryContainer = Color(0xFFE4ECF7),
    background = Color(0xFF111B2B), onBackground = Color(0xFFE4ECF7),
    surface = Color(0xFF111B2B), onSurface = Color(0xFFE4ECF7), onSurfaceVariant = Color(0xFFA0B0C6),
    surfaceContainerLowest = Color(0xFF0D1522), surfaceContainerLow = Color(0xFF19263A),
    surfaceContainer = Color(0xFF142238), surfaceContainerHigh = Color(0xFF223652), surfaceContainerHighest = Color(0xFF2C3B52),
    outline = Color(0xFF5B6E8A), outlineVariant = Color(0xFF2C3B52),
    error = Color(0xFFF19B94),
    inverseSurface = Color(0xFF263A59), inverseOnSurface = Color(0xFFE4ECF7),
)

/** Tema do Caderno, com o papel de carta e os fundos escolhidos em Aparência. */
@Composable
fun TemaCaderno(
    escuro: Boolean = isSystemInDarkTheme(),
    papelDeCarta: Boolean = false,
    fundoPagina: ImageBitmap? = null,
    fundoEditor: ImageBitmap? = null,
    conteudo: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalVisual provides Visual(escuro, papelDeCarta, fundoPagina, fundoEditor)) {
        MaterialTheme(colorScheme = if (escuro) Escuro else Claro, content = conteudo)
    }
}
