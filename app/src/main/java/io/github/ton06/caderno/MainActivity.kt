package io.github.ton06.caderno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.ui.NotasViewModel
import io.github.ton06.caderno.ui.TelaPrincipal
import io.github.ton06.caderno.ui.TemaCaderno
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private val notas: NotasViewModel by viewModels {
        viewModelFactory {
            initializer { NotasViewModel((application as CadernoApp).notas, MutableStateFlow(ESPACO_APARELHO)) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaCaderno {
                TelaPrincipal(notas)
            }
        }
    }
}
