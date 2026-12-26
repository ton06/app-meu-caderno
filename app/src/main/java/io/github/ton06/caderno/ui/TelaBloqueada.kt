package io.github.ton06.caderno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ton06.caderno.AppInfo

/**
 * Bloqueado, o diário sai da composição inteiro (D4): notas, diálogos,
 * atalhos e acessibilidade somem juntos. O estado de tela e rolagem fica no
 * `rememberSaveableStateHolder` para voltar à mesma aba depois do desbloqueio.
 */
@Composable
fun ComBloqueio(
    vm: BloqueioViewModel,
    aoPedir: (Pedido) -> Unit,
    conteudo: @Composable () -> Unit,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val estados = rememberSaveableStateHolder()
    LaunchedEffect(estado.bloqueado) {
        if (estado.bloqueado && vm.podeOferecer()) aoPedir(Pedido.DESBLOQUEAR)
    }
    if (estado.bloqueado) {
        TelaBloqueada(aoDesbloquear = { aoPedir(Pedido.DESBLOQUEAR) })
    } else {
        estados.SaveableStateProvider("diario") { conteudo() }
    }
    estado.aviso?.let { aviso ->
        AlertDialog(
            onDismissRequest = {},
            text = {
                Text(
                    when (aviso) {
                        AvisoDoBloqueio.SEM_BLOQUEIO_DE_TELA ->
                            "Para usar o bloqueio, configure antes um desenho, PIN ou senha nas configurações de segurança do aparelho."
                        AvisoDoBloqueio.DESATIVADO ->
                            "O bloqueio do app foi desativado porque o aparelho não tem mais desenho, PIN nem senha. Suas notas continuam aqui."
                    },
                )
            },
            confirmButton = { TextButton(onClick = vm::fecharAviso) { Text("Entendi") } },
        )
    }
}

/** P6: só o nome, um texto fixo e o botão, no tema escolhido e sem plano de fundo. */
@Composable
private fun TelaBloqueada(aoDesbloquear: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(AppInfo.NOME, style = MaterialTheme.typography.titleLarge)
            Text("O diário está bloqueado.", style = MaterialTheme.typography.bodyLarge)
            Button(onClick = aoDesbloquear) { Text("Desbloquear") }
        }
    }
}
