package io.github.ton06.caderno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.ton06.caderno.ui.TelaInicial
import io.github.ton06.caderno.ui.TemaCaderno

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaCaderno {
                TelaInicial()
            }
        }
    }
}
