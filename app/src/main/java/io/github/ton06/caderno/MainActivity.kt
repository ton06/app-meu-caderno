package io.github.ton06.caderno

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.lifecycleScope
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Gamificacao
import java.time.LocalDate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ton06.caderno.dominio.Alvo
import io.github.ton06.caderno.ui.AparenciaViewModel
import io.github.ton06.caderno.ui.FotoViewModel
import io.github.ton06.caderno.ui.NotasViewModel
import io.github.ton06.caderno.ui.lembrarImagem
import io.github.ton06.caderno.ui.ServidorViewModel
import io.github.ton06.caderno.ui.TelaPrincipal
import io.github.ton06.caderno.ui.TemaCaderno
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
    private val app get() = application as CadernoApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        app.agendador.periodico()
        // Trocar de espaço (conectar, escolher outro servidor) sincroniza na hora.
        lifecycleScope.launch { app.configuracao.espacoAtivo.collect { app.agendador.agora() } }
        setContent {
            val visual by aparencia.estado.collectAsStateWithLifecycle()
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
                TelaPrincipal(
                    notas, servidor, app.sincronizacao,
                    aoAtualizar = { lifecycleScope.launch { app.sincronizacao.executar(avisarErro = true) } },
                    presenca = app.presenca,
                    aparencia = aparencia,
                    foto = foto,
                )
            }
        }
    }

    override fun onStop() {
        // O texto não guardado é preservado antes de o processo poder ser encerrado (D5).
        runBlocking { withTimeoutOrNull(2_000) { notas.preservarAgora() } }
        super.onStop()
    }

    override fun onStart() {
        super.onStart()
        // Presença do dia (spec 07): conta quando o app aparece, como na web.
        Gamificacao.registrarPresenca(app.presenca, LocalDate.now())
        app.agendador.agora()
    }
}
