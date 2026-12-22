package io.github.ton06.caderno.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.ton06.caderno.dominio.Datas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaPrincipal(vm: NotasViewModel, relogio: () -> Long = System::currentTimeMillis) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm) { mostrarMensagens(vm, snackbar) }
    val agora = relogio()
    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column {
                    Text(Datas.hojePorExtenso(agora), style = MaterialTheme.typography.labelSmall)
                    Text("Caderno")
                }
            })
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        TelaNotas(vm, agora, Modifier.imePadding(), padding)
    }
}
