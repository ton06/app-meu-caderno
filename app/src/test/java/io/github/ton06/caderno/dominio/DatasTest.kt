package io.github.ton06.caderno.dominio

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class DatasTest {
    private val zona = ZoneId.of("America/Sao_Paulo")
    private fun ms(ano: Int, mes: Int, dia: Int, hora: Int = 12, minuto: Int = 0) =
        ZonedDateTime.of(ano, mes, dia, hora, minuto, 0, 0, zona).toInstant().toEpochMilli()

    private val agora = ms(2026, 12, 22, 18, 30)

    @Test
    fun dataEHoraSempreCompletas() {
        assertEquals("22 de dez. de 2026 às 14:35", Datas.formatar(ms(2026, 12, 22, 14, 35), zona))
        assertEquals("5 de dez. de 2025 às 09:05", Datas.formatar(ms(2025, 12, 5, 9, 5), zona))
    }

    @Test
    fun hojePorExtenso() = assertEquals("TERÇA-FEIRA, 22 DE DEZEMBRO", Datas.hojePorExtenso(agora, zona))
}
