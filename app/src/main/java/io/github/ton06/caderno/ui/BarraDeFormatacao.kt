package io.github.ton06.caderno.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ton06.caderno.dominio.Formato

/** Os 12 botões da web, na mesma ordem; rola na horizontal em telas estreitas. */
@Composable
fun BarraDeFormatacao(aoFormatar: (Formato) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
        for (formato in Formato.entries) {
            TextButton(
                onClick = { aoFormatar(formato) },
                modifier = Modifier.semantics { contentDescription = formato.rotulo },
            ) {
                Text(
                    formato.simbolo,
                    fontWeight = if (formato == Formato.NEGRITO) FontWeight.Bold else null,
                    fontStyle = if (formato == Formato.ITALICO) FontStyle.Italic else null,
                    fontFamily = if (formato == Formato.CODIGO) FontFamily.Monospace else null,
                )
            }
        }
    }
}
