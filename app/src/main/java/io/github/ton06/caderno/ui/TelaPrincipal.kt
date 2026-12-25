package io.github.ton06.caderno.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ton06.caderno.AppInfo
import io.github.ton06.caderno.R
import io.github.ton06.caderno.dominio.Armazem
import io.github.ton06.caderno.dominio.Datas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.sinc.Sincronizacao
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale

enum class Tela { NOTAS, SERVIDOR, APARENCIA }

enum class Aba(val rotulo: String, val contorno: Int, val cheio: Int) {
    NOTAS("Notas", R.drawable.ic_aba_notas, R.drawable.ic_aba_notas_cheio),
    FIXADAS("Fixadas", R.drawable.ic_aba_fixadas, R.drawable.ic_aba_fixadas_cheio),
    CALENDARIO("Calendário", R.drawable.ic_aba_calendario, R.drawable.ic_aba_calendario_cheio),
    PERFIL("Perfil", R.drawable.ic_aba_perfil, R.drawable.ic_aba_perfil_cheio),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaPrincipal(
    vm: NotasViewModel,
    servidor: ServidorViewModel? = null,
    sincronizacao: Sincronizacao? = null,
    aoAtualizar: () -> Unit = {},
    relogio: () -> Long = System::currentTimeMillis,
    calendario: EstadoDoCalendario = remember { EstadoDoCalendario(relogio) },
    presenca: Armazem? = null,
    aparencia: AparenciaViewModel? = null,
    foto: FotoViewModel? = null,
    bloqueio: Boolean? = null,
    aoMudarBloqueio: () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm) { mostrarMensagens(vm, snackbar) }
    LaunchedEffect(foto) { foto?.mensagens?.collect { snackbar.showSnackbar(it) } }
    LaunchedEffect(aparencia) { aparencia?.mensagens?.collect { snackbar.showSnackbar(it) } }
    val fundo = LocalVisual.current.fundoPagina
    val escuro = LocalVisual.current.escuro
    LaunchedEffect(sincronizacao) { sincronizacao?.mensagens?.collect { snackbar.showSnackbar(it) } }
    val sincronizando by (sincronizacao?.sincronizando ?: remember { MutableStateFlow(false) }).collectAsStateWithLifecycle()
    val pendentes by vm.pendentes.collectAsStateWithLifecycle()
    val espaco by (servidor?.espacoAtivo ?: remember { MutableStateFlow(ESPACO_APARELHO) }).collectAsStateWithLifecycle()
    var tela by rememberSaveable { mutableStateOf(Tela.NOTAS) }
    var aba by rememberSaveable { mutableStateOf(Aba.NOTAS) }
    val agora = relogio()
    val raiz = remember { FocusRequester() }
    val focoDaBusca = remember { FocusRequester() }
    val editor by vm.editor.collectAsStateWithLifecycle()
    // Sem nada focado o Android não entrega teclas ao Compose; a raiz recebe o foco.
    LaunchedEffect(editor.aberto, tela) { if (!editor.aberto) runCatching { raiz.requestFocus() } }
    BackHandler(enabled = tela != Tela.NOTAS) {
        servidor?.recomecar()
        tela = Tela.NOTAS
    }
    Scaffold(
        // Fundo da página sob o véu da web (`--wallpaper-tint`).
        containerColor = if (fundo != null) Color.Transparent else MaterialTheme.colorScheme.background,
        modifier = Modifier
            .then(
                if (fundo == null) Modifier else Modifier.drawBehind {
                    cobrir(fundo)
                    drawRect(if (escuro) Color(5, 12, 24, 64) else Color(255, 255, 255, 31))
                },
            )
            .focusRequester(raiz)
            .focusable()
            .onPreviewKeyEvent { tela == Tela.NOTAS && atalhoGlobal(it) { aba = Aba.NOTAS; vm.abrirEditor() } }
            .onKeyEvent { tela == Tela.NOTAS && (aba == Aba.NOTAS || aba == Aba.FIXADAS) && atalhoDaBusca(it) { focoDaBusca.requestFocus() } }
            .testTag("raiz"),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (tela != Tela.NOTAS) {
                        IconButton(onClick = { servidor?.recomecar(); tela = Tela.NOTAS }) {
                            Text("←", modifier = Modifier.semantics { contentDescription = "Voltar" })
                        }
                    }
                },
                title = {
                    if (tela == Tela.SERVIDOR) {
                        Text("Servidor")
                    } else if (tela == Tela.APARENCIA) {
                        Text("Aparência")
                    } else {
                        Column {
                            Text(Datas.hojePorExtenso(agora), style = MaterialTheme.typography.labelSmall)
                            Text(AppInfo.NOME, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                },
                actions = {
                    if (tela == Tela.NOTAS && espaco != ESPACO_APARELHO) {
                        Text(
                            when {
                                sincronizando -> "Sincronizando…"
                                pendentes == 1 -> "1 pendente"
                                pendentes > 1 -> "$pendentes pendentes"
                                else -> ""
                            },
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    if (servidor != null && tela == Tela.NOTAS) BotaoDaConta(servidor, foto) { tela = Tela.SERVIDOR }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (tela == Tela.NOTAS && aba == Aba.NOTAS && !editor.aberto) {
                FloatingActionButton(onClick = { vm.abrirEditor() }) {
                    Text(
                        "+",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.semantics { contentDescription = "Nova nota" },
                    )
                }
            }
        },
        bottomBar = {
            if (tela == Tela.NOTAS) {
                NavigationBar {
                    Aba.entries.filter { it != Aba.PERFIL || presenca != null }.forEach { a ->
                        NavigationBarItem(
                            selected = aba == a, onClick = { aba = a },
                            icon = { Icon(painterResource(if (aba == a) a.cheio else a.contorno), contentDescription = null) },
                            label = { Text(a.rotulo) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        when {
            tela == Tela.NOTAS && aba == Aba.PERFIL && presenca != null -> {
                val lista by (servidor?.servidores ?: remember { MutableStateFlow(emptyList()) }).collectAsStateWithLifecycle()
                val nome = lista.firstOrNull { it.espaco == espaco }?.usuario ?: "Só no aparelho"
                TelaPerfil(
                    vm, nome, presenca, relogio, padding, foto,
                    aoAbrirAparencia = aparencia?.let { { tela = Tela.APARENCIA } },
                    bloqueio = bloqueio,
                    aoMudarBloqueio = aoMudarBloqueio,
                )
            }
            tela == Tela.NOTAS && aba == Aba.CALENDARIO -> TelaCalendario(vm, calendario, padding) { nota ->
                vm.abrirEditor(nota)
                aba = Aba.NOTAS
            }
            tela == Tela.NOTAS -> key(aba) { // cada aba com a sua rolagem
                TelaNotas(
                    vm, Modifier.imePadding(), padding, focoDaBusca,
                    atualizando = sincronizando,
                    aoAtualizar = aoAtualizar.takeIf { espaco != ESPACO_APARELHO },
                    aoEditarFixada = if (aba != Aba.FIXADAS) null else { nota ->
                        vm.abrirEditor(nota)
                        aba = Aba.NOTAS
                    },
                )
            }
            tela == Tela.APARENCIA -> aparencia?.let { TelaAparencia(it, padding) }
            else -> servidor?.let { TelaServidor(it, padding) }
        }
    }
}

/** Foto do perfil ou inicial da conta ativa; "Aparelho" quando não há servidor. */
@Composable
private fun BotaoDaConta(servidor: ServidorViewModel, foto: FotoViewModel?, aoAbrir: () -> Unit) {
    val ativo by servidor.espacoAtivo.collectAsStateWithLifecycle()
    val lista by servidor.servidores.collectAsStateWithLifecycle()
    val conta = lista.firstOrNull { it.espaco == ativo }
    val bytes by (foto?.foto ?: remember { MutableStateFlow(null) }).collectAsStateWithLifecycle()
    val imagem = lembrarImagem(bytes, 128)
    FilledTonalButton(
        onClick = aoAbrir,
        modifier = Modifier.semantics { contentDescription = "Servidor e conta" },
    ) {
        if (ativo == ESPACO_APARELHO || conta == null) {
            Text("Aparelho")
        } else if (imagem != null) {
            Image(imagem, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(28.dp).clip(CircleShape))
        } else {
            Text(conta.usuario.firstOrNull()?.uppercase() ?: "?")
        }
    }
}
