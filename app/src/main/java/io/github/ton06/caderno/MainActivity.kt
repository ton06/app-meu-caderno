package io.github.ton06.caderno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.ton06.caderno.ui.NotasViewModel
import io.github.ton06.caderno.ui.ServidorViewModel
import io.github.ton06.caderno.ui.TelaPrincipal
import io.github.ton06.caderno.ui.TemaCaderno

class MainActivity : ComponentActivity() {
    private val notas: NotasViewModel by viewModels {
        viewModelFactory {
            initializer { NotasViewModel(app.notas, app.configuracao.espacoAtivo) }
        }
    }
    private val servidor: ServidorViewModel by viewModels {
        viewModelFactory {
            initializer { ServidorViewModel(app.configuracao, { url, ca -> app.cliente(url, ca) }) }
        }
    }
    private val app get() = application as CadernoApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaCaderno {
                TelaPrincipal(notas, servidor)
            }
        }
    }
}
