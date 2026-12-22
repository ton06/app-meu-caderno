package io.github.ton06.caderno.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Verde = Color(0xFF2F725C)
private val Papel = Color(0xFFF5F4EF)

private val Claro = lightColorScheme(primary = Verde, background = Papel, surface = Papel)
private val Escuro = darkColorScheme(primary = Color(0xFF8FCFB4))

/** Tema do Caderno: segue o modo claro ou escuro do sistema. */
@Composable
fun TemaCaderno(escuro: Boolean = isSystemInDarkTheme(), conteudo: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (escuro) Escuro else Claro, content = conteudo)
}
