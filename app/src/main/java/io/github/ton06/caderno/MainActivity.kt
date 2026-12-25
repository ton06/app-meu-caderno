package io.github.ton06.caderno

import android.app.KeyguardManager
import android.content.ActivityNotFoundException
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.ton06.caderno.dominio.Alvo
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Gamificacao
import io.github.ton06.caderno.ui.AparenciaViewModel
import io.github.ton06.caderno.ui.BloqueioViewModel
import io.github.ton06.caderno.ui.ComBloqueio
import io.github.ton06.caderno.ui.EstadoDoCalendario
import io.github.ton06.caderno.ui.FotoViewModel
import io.github.ton06.caderno.ui.NotasViewModel
import io.github.ton06.caderno.ui.Pedido
import io.github.ton06.caderno.ui.ServidorViewModel
import io.github.ton06.caderno.ui.TelaPrincipal
import io.github.ton06.caderno.ui.TemaCaderno
import io.github.ton06.caderno.ui.lembrarImagem
import java.time.LocalDate
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

class MainActivity : ComponentActivity() {
    private val notas: NotasViewModel by viewModels {
        viewModelFactory {
            initializer { NotasViewModel(app.notas, app.configuracao.espacoAtivo) }
        }
    }
    private val servidor: ServidorViewModel by viewModels {
        viewModelFactory {
            initializer {
                ServidorViewModel(
                    app.configuracao, { url, ca -> app.cliente(url, ca) },
                    notasDoAparelho = { app.notas.contar(ESPACO_APARELHO) },
                    moverParaServidor = { espaco -> app.notas.moverDoAparelho(espaco) },
                )
            }
        }
    }
    private val aparencia: AparenciaViewModel by viewModels {
        viewModelFactory {
            initializer { AparenciaViewModel(app.aparencia, app.fundos, app.configuracao.espacoAtivo, app::galeria) }
        }
    }
    private val foto: FotoViewModel by viewModels {
        viewModelFactory { initializer { FotoViewModel(app.foto) } }
    }
    private val bloqueio: BloqueioViewModel by viewModels {
        viewModelFactory {
            initializer {
                BloqueioViewModel(app.bloqueio, temBloqueioDeTela = { getSystemService(KeyguardManager::class.java).isDeviceSecure() })
            }
        }
    }
    // Registrado em campo, como pede o ActivityResultRegistry: o resultado espera o ON_START (D6).
    private val confirmacao = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        bloqueio.responder(resultado.resultCode == RESULT_OK)
    }
    private val app get() = application as CadernoApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Antes do primeiro quadro, para a lista de recentes e as capturas já nascerem protegidas.
        protegerJanela(bloqueio.estado.value.ligado)
        lifecycleScope.launch { bloqueio.estado.collect { protegerJanela(it.ligado) } }
        enableEdgeToEdge()
        app.agendador.periodico()
        // Trocar de espaço (conectar, escolher outro servidor) sincroniza na hora.
        lifecycleScope.launch { app.configuracao.espacoAtivo.collect { app.agendador.agora() } }
        setContent {
            val visual by aparencia.estado.collectAsStateWithLifecycle()
            val estadoBloqueio by bloqueio.estado.collectAsStateWithLifecycle()
            val calendario = remember { EstadoDoCalendario() }
            val tema = visual.tema.efetivo(isSystemInDarkTheme())
            // Sem isto, os ícones das barras seguem o telefone e somem num tema oposto.
            LaunchedEffect(tema.escuro) {
                val barra = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { tema.escuro }
                enableEdgeToEdge(barra, barra)
            }
            TemaCaderno(
                tema = tema,
                papelDeCarta = visual.papelDeCarta,
                fundoPagina = lembrarImagem(visual.imagens[Alvo.PAGINA], 1600),
                fundoEditor = lembrarImagem(visual.imagens[Alvo.EDITOR], 1200),
            ) {
                ComBloqueio(bloqueio, aoPedir = ::pedir) {
                    TelaPrincipal(
                        notas, servidor, app.sincronizacao,
                        aoAtualizar = { lifecycleScope.launch { app.sincronizacao.executar(avisarErro = true) } },
                        calendario = calendario,
                        presenca = app.presenca,
                        aparencia = aparencia,
                        foto = foto,
                        bloqueio = estadoBloqueio.ligado,
                        aoMudarBloqueio = { pedir(if (estadoBloqueio.ligado) Pedido.DESLIGAR else Pedido.LIGAR) },
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        bloqueio.aoEntrar()
        // Presença do dia (spec 07): conta quando o app aparece, como na web.
        Gamificacao.registrarPresenca(app.presenca, LocalDate.now())
        app.agendador.agora()
    }

    override fun onStop() {
        // Anota a saída antes da gravação, que pode levar até 2 s e adiaria o prazo (spec 03).
        bloqueio.aoSair()
        // O texto não guardado é preservado antes de o processo poder ser encerrado (D5 da spec 02).
        runBlocking { withTimeoutOrNull(2_000) { notas.preservarAgora() } }
        super.onStop()
    }

    private fun pedir(pedido: Pedido) {
        if (!bloqueio.pedir(pedido)) return
        @Suppress("DEPRECATION")
        // atalho: createConfirmDeviceCredentialIntent está obsoleto desde a API 29; rever se sair do SDK ou falhar em aparelho.
        val intent = getSystemService(KeyguardManager::class.java)
            .createConfirmDeviceCredentialIntent(AppInfo.NOME, "Confirme sua identidade para continuar.")
        if (intent == null) {
            bloqueio.responder(false)
            return
        }
        try {
            confirmacao.launch(intent)
        } catch (_: ActivityNotFoundException) {
            bloqueio.responder(false)
        }
    }

    private fun protegerJanela(ligado: Boolean) {
        if (ligado) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
