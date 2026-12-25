package io.github.ton06.caderno

import android.os.Looper
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.ui.NotasViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    private val app get() = ApplicationProvider.getApplicationContext<CadernoApp>()

    @Before
    fun preparar() = WorkManagerTestInitHelper.initializeTestWorkManager(app)

    private fun esperar(motivo: String, condicao: () -> Boolean) {
        val limite = System.currentTimeMillis() + 5_000
        while (!condicao()) {
            shadowOf(Looper.getMainLooper()).idle()
            if (System.currentTimeMillis() > limite) throw AssertionError("tempo esgotado: $motivo")
            Thread.sleep(10)
        }
    }

    @Test
    fun onStopDeixaORascunhoGravadoAntesDeRetornar() {
        val controlador = Robolectric.buildActivity(MainActivity::class.java).setup()
        val vm = ViewModelProvider(controlador.get())[NotasViewModel::class.java]
        esperar("restauração inicial") { !vm.editor.value.restaurando }
        vm.abrirEditor()
        vm.digitar(TextFieldValue("texto"))
        assertNull(runBlocking { app.notas.rascunho(ESPACO_APARELHO) })

        controlador.pause().stop()

        assertEquals("texto", runBlocking { app.notas.rascunho(ESPACO_APARELHO)?.texto })
    }
}
