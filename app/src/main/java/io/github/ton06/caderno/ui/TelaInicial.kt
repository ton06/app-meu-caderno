package io.github.ton06.caderno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.ton06.caderno.AppInfo
import io.github.ton06.caderno.R

/** Tela provisória até a lista de notas da spec 02. */
@Composable
fun TelaInicial() {
    Scaffold { espaco ->
        Column(
            modifier = Modifier.fillMaxSize().padding(espaco),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(AppInfo.NOME, style = MaterialTheme.typography.displaySmall)
            Text(
                stringResource(R.string.tela_inicial_subtitulo),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Preview
@Composable
private fun TelaInicialPreview() {
    TemaCaderno { TelaInicial() }
}
