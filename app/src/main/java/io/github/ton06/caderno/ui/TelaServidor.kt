package io.github.ton06.caderno.ui

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ton06.caderno.dominio.ESPACO_APARELHO

@Composable
fun TelaServidor(vm: ServidorViewModel, padding: PaddingValues) {
    val f by vm.formulario.collectAsStateWithLifecycle()
    val servidores by vm.servidores.collectAsStateWithLifecycle()
    val ativo by vm.espacoAtivo.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val seletor = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val resolver = contexto.contentResolver
        val nome = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: "certificado"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: byteArrayOf()
        vm.importarCa(nome, bytes)
    }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(padding).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Onde ficam as notas", style = MaterialTheme.typography.titleMedium)
        Opcao("Só no aparelho", "Sem servidor; nada sai deste telefone.", ativo == ESPACO_APARELHO) {
            vm.ativar(ESPACO_APARELHO)
        }
        for (s in servidores) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Opcao(s.url, "Conta ${s.usuario}", ativo == s.espaco, Modifier.weight(1f)) { vm.ativar(s.espaco) }
                TextButton(onClick = { vm.sair(s.espaco) }) { Text("Sair") }
            }
        }

        Text("Conectar um servidor Memos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        OutlinedTextField(
            value = f.endereco,
            onValueChange = { v -> vm.editar { it.copy(endereco = v) } },
            label = { Text("Endereço (https://)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { seletor.launch(arrayOf("*/*")) }) { Text("Importar CA") }
            Text(
                f.nomeDaCa?.let { "CA: $it" } ?: "Opcional: só para servidores com CA própria, como o do homelab.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ModoDeEntrada.entries.forEachIndexed { i, modo ->
                SegmentedButton(
                    selected = f.modo == modo,
                    onClick = { vm.editar { it.copy(modo = modo) } },
                    shape = SegmentedButtonDefaults.itemShape(i, ModoDeEntrada.entries.size),
                ) { Text(if (modo == ModoDeEntrada.SENHA) "Usuário e senha" else "Token") }
            }
        }
        if (f.modo == ModoDeEntrada.SENHA) {
            OutlinedTextField(
                value = f.usuario, onValueChange = { v -> vm.editar { it.copy(usuario = v) } },
                label = { Text("Usuário") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = f.senha, onValueChange = { v -> vm.editar { it.copy(senha = v) } },
                label = { Text("Senha") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "A senha não é guardada: o app cria um token \"Caderno Android\", que pode ser revogado no Memos.",
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            OutlinedTextField(
                value = f.token, onValueChange = { v -> vm.editar { it.copy(token = v) } },
                label = { Text("Token de acesso pessoal") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        f.erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        f.aviso?.let { Text(it, color = MaterialTheme.colorScheme.tertiary) }
        if (f.conectado) Text("Conectado. As notas deste servidor estão ativas.", color = MaterialTheme.colorScheme.primary)
        Button(onClick = vm::conectar, enabled = !f.conectando, modifier = Modifier.fillMaxWidth()) {
            Text(if (f.conectando) "Conectando..." else "Conectar")
        }
    }
    f.perguntaEnvio?.let { n ->
        AlertDialog(
            onDismissRequest = {},
            text = { Text("Enviar as $n notas deste aparelho para o servidor? Se não, elas continuam em \"Só no aparelho\".") },
            confirmButton = { TextButton(onClick = { vm.responderEnvio(true) }) { Text("Enviar") } },
            dismissButton = { TextButton(onClick = { vm.responderEnvio(false) }) { Text("Manter no aparelho") } },
        )
    }
}

@Composable
private fun Opcao(titulo: String, detalhe: String, marcada: Boolean, modifier: Modifier = Modifier, aoEscolher: () -> Unit) {
    Row(
        modifier.selectable(selected = marcada, onClick = aoEscolher, role = Role.RadioButton).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = marcada, onClick = null)
        Column(Modifier.padding(start = 8.dp)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            Text(detalhe, style = MaterialTheme.typography.bodySmall)
        }
    }
}
