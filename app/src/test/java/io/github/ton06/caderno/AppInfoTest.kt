package io.github.ton06.caderno

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppInfoTest {
    /** Mudar isto criaria outro app ao lado do atual, sem as notas do aparelho. */
    @Test
    fun `applicationId e o combinado na spec 01`() {
        assertEquals("io.github.ton06.caderno", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun `nome completo no app e curto embaixo do icone`() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        val pacotes: PackageManager = contexto.packageManager
        val inicio = pacotes.getLaunchIntentForPackage(contexto.packageName)!!
        assertEquals("Meu diário de pensamentos", AppInfo.NOME)
        assertEquals("Meu diário de pensamentos", contexto.applicationInfo.loadLabel(pacotes).toString())
        assertEquals("Meu diário", pacotes.resolveActivity(inicio, 0)!!.loadLabel(pacotes).toString())
    }
}
