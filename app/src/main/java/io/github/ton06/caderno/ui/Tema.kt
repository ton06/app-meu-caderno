package io.github.ton06.caderno.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import io.github.ton06.caderno.dominio.Tema

// Cores das variáveis de `home-lab/memos-web/styles.css` (sabatina 08, P2), com o
// texto de apoio, o destaque e o erro ajustados para 4,5:1 (`ContrasteTest`).
private val Claro = lightColorScheme(
    primary = Color(0xFF2E705B), onPrimary = Color(0xFFFFFEFA),
    primaryContainer = Color(0xFFE6EFE7), onPrimaryContainer = Color(0xFF245C49),
    secondaryContainer = Color(0xFFDCE8C8), onSecondaryContainer = Color(0xFF263B34),
    background = Color(0xFFF5F4EF), onBackground = Color(0xFF263B34),
    surface = Color(0xFFF5F4EF), onSurface = Color(0xFF263B34), onSurfaceVariant = Color(0xFF5E6661),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFEFA),
    surfaceContainer = Color(0xFFEEEFE8), surfaceContainerHigh = Color(0xFFE9EEE7), surfaceContainerHighest = Color(0xFFE6E5DC),
    outline = Color(0xFFA0A49B), outlineVariant = Color(0xFFE6E5DC),
    error = Color(0xFFA94442), errorContainer = Color(0xFFFBEFED),
    inverseSurface = Color(0xFF263B34), inverseOnSurface = Color(0xFFFFFEFA),
)

private val Escuro = darkColorScheme(
    primary = Color(0xFF8AB4F8), onPrimary = Color(0xFF111B2B),
    primaryContainer = Color(0xFF263751), onPrimaryContainer = Color(0xFFE4ECF7),
    secondaryContainer = Color(0xFF2B3A52), onSecondaryContainer = Color(0xFFE4ECF7),
    background = Color(0xFF111B2B), onBackground = Color(0xFFE4ECF7),
    surface = Color(0xFF111B2B), onSurface = Color(0xFFE4ECF7), onSurfaceVariant = Color(0xFFA8B7CB),
    surfaceContainerLowest = Color(0xFF0D1522), surfaceContainerLow = Color(0xFF19263A),
    surfaceContainer = Color(0xFF142238), surfaceContainerHigh = Color(0xFF223652), surfaceContainerHighest = Color(0xFF2C3B52),
    outline = Color(0xFF5B6E8A), outlineVariant = Color(0xFF2C3B52),
    error = Color(0xFFF19B94),
    inverseSurface = Color(0xFF263A59), inverseOnSurface = Color(0xFFE4ECF7),
)

private val Preto = darkColorScheme(
    primary = Color(0xFFB9C7DC), onPrimary = Color(0xFF16181C),
    primaryContainer = Color(0xFF2B2F36), onPrimaryContainer = Color(0xFFD9D9D9),
    secondary = Color(0xFFD9D9D9), onSecondary = Color(0xFF16181C),
    secondaryContainer = Color(0xFF26282C), onSecondaryContainer = Color(0xFFD9D9D9),
    background = Color(0xFF0A0A0B), onBackground = Color(0xFFD9D9D9),
    surface = Color(0xFF0A0A0B), onSurface = Color(0xFFD9D9D9),
    surfaceVariant = Color(0xFF26282C), onSurfaceVariant = Color(0xFFA6A8AD),
    surfaceContainerLowest = Color(0xFF000000), surfaceContainerLow = Color(0xFF151618),
    surfaceContainer = Color(0xFF121315), surfaceContainerHigh = Color(0xFF1C1D20), surfaceContainerHighest = Color(0xFF1F2124),
    outline = Color(0xFF6C6E73), outlineVariant = Color(0xFF303236),
    error = Color(0xFFF19B94),
    inverseSurface = Color(0xFF33363B), inverseOnSurface = Color(0xFFE6E6E6),
)

/**
 * Tema claro a partir de oito cores: [destaque] nos botões e links, [realce] no
 * botão + e no dia escolhido, [apoio] nas notas fixadas, [base] no menu, no
 * editor e nos diálogos, [tinta] no texto e [suave] no texto secundário.
 */
private fun colorido(
    destaque: Long, realce: Long, apoio: Long, fundo: Long, cartao: Long, base: Long, tinta: Long, suave: Long,
) = lightColorScheme(
    primary = Color(destaque), onPrimary = Color.White,
    primaryContainer = Color(realce), onPrimaryContainer = Color(tinta),
    secondary = Color(destaque), onSecondary = Color.White,
    secondaryContainer = Color(apoio), onSecondaryContainer = Color(tinta),
    background = Color(fundo), onBackground = Color(tinta),
    surface = Color(fundo), onSurface = Color(tinta),
    surfaceVariant = Color(base), onSurfaceVariant = Color(suave),
    surfaceContainerLowest = Color(cartao), surfaceContainerLow = Color(cartao),
    surfaceContainer = Color(base), surfaceContainerHigh = Color(base), surfaceContainerHighest = Color(base),
    outline = Color(suave), outlineVariant = Color(realce),
    error = Color(0xFF9B1C1C), errorContainer = Color(0xFFFBEFED),
    inverseSurface = Color(tinta), inverseOnSurface = Color(cartao),
)

private val CORES = mapOf(
    Tema.CLARO to Claro,
    Tema.ESCURO to Escuro,
    Tema.PRETO to Preto,
    Tema.ROSA to colorido(0xFFA3154F, 0xFFFFB3CC, 0xFFFFC9DA, 0xFFFFE3EC, 0xFFFFF5F8, 0xFFFFD3E1, 0xFF3D0A20, 0xFF7A3350),
    Tema.LAVANDA to colorido(0xFF5B2FB0, 0xFFCDB7FF, 0xFFDCCBFF, 0xFFEDE4FF, 0xFFFAF7FF, 0xFFE1D3FF, 0xFF23104A, 0xFF574580),
    Tema.OCEANO to colorido(0xFF005A84, 0xFF8FD3F5, 0xFFB0E0F7, 0xFFD9F0FB, 0xFFF4FBFF, 0xFFC4E7F8, 0xFF06283A, 0xFF2F5A70),
    Tema.POR_DO_SOL to colorido(0xFFA03200, 0xFFFFB58A, 0xFFFFCBA8, 0xFFFFE6D3, 0xFFFFF7F0, 0xFFFFD8BC, 0xFF401602, 0xFF7A4326),
    Tema.MENTA to colorido(0xFF2F6B57, 0xFFD3EFE4, 0xFFDFF3EB, 0xFFF1FAF6, 0xFFFDFFFE, 0xFFE6F5EF, 0xFF22382F, 0xFF55695F),
    Tema.PESSEGO to colorido(0xFF8F4A2B, 0xFFFBE0D2, 0xFFFCE8DD, 0xFFFEF6F1, 0xFFFFFDFB, 0xFFFAEDE4, 0xFF43302A, 0xFF75605A),
    Tema.AZUL_BEBE to colorido(0xFF35618A, 0xFFD9E9F8, 0xFFE4EFFA, 0xFFF3F8FD, 0xFFFDFEFF, 0xFFE9F2FA, 0xFF23323F, 0xFF566779),
    Tema.DIARIO_DE_PAPEL to colorido(0xFF1F3A6E, 0xFFE8DCC0, 0xFFF0E3BE, 0xFFF3EAD3, 0xFFFFFBEF, 0xFFEADFC4, 0xFF1B2A4A, 0xFF4E5870),
    Tema.PAPEL_ANTIGO to colorido(0xFF6B3E1B, 0xFFE3C98F, 0xFFE8D29C, 0xFFEAD9B0, 0xFFF5E8C8, 0xFFDFCB9C, 0xFF3E2713, 0xFF624527),
)

/** Cores de um tema já resolvido por [Tema.efetivo]. */
internal fun cores(tema: Tema): ColorScheme = CORES.getValue(tema)

private val Comum = Typography()

/** A serifa do próprio Android, para o Diário de papel. */
private val Serifada = with(Comum) {
    fun TextStyle.serifa() = copy(fontFamily = FontFamily.Serif)
    copy(
        displayLarge = displayLarge.serifa(), displayMedium = displayMedium.serifa(), displaySmall = displaySmall.serifa(),
        headlineLarge = headlineLarge.serifa(), headlineMedium = headlineMedium.serifa(), headlineSmall = headlineSmall.serifa(),
        titleLarge = titleLarge.serifa(), titleMedium = titleMedium.serifa(), titleSmall = titleSmall.serifa(),
        bodyLarge = bodyLarge.serifa(), bodyMedium = bodyMedium.serifa(), bodySmall = bodySmall.serifa(),
        labelLarge = labelLarge.serifa(), labelMedium = labelMedium.serifa(), labelSmall = labelSmall.serifa(),
    )
}

/** Tema do app, com o papel de carta e os fundos escolhidos em Aparência. */
@Composable
fun TemaCaderno(
    tema: Tema,
    papelDeCarta: Boolean = false,
    fundoPagina: ImageBitmap? = null,
    fundoEditor: ImageBitmap? = null,
    conteudo: @Composable () -> Unit,
) {
    val visual = Visual(tema.escuro, tema.pauta ?: papelDeCarta, carta(tema), fundoPagina, fundoEditor)
    CompositionLocalProvider(LocalVisual provides visual) {
        MaterialTheme(
            colorScheme = cores(tema),
            typography = if (tema == Tema.DIARIO_DE_PAPEL) Serifada else Comum,
            content = conteudo,
        )
    }
}
