package io.github.ton06.caderno

import org.junit.Assert.assertEquals
import org.junit.Test

class AppInfoTest {
    @Test
    fun `identificador do app e o combinado na spec`() {
        assertEquals("io.github.ton06.caderno", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun `nome visivel do app e Caderno`() {
        assertEquals("Caderno", AppInfo.NOME)
    }
}
