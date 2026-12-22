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
    fun semData() = assertEquals("Agora mesmo", Datas.formatar(null, agora, zona))

    @Test
    fun mesmoDiaMostraHora() = assertEquals("09:05", Datas.formatar(ms(2026, 12, 22, 9, 5), agora, zona))

    @Test
    fun mesmoAnoMostraDiaEMes() = assertEquals("5 de dez.", Datas.formatar(ms(2026, 12, 5), agora, zona))

    @Test
    fun outroAnoMostraAno() = assertEquals("5 de dez. de 2025", Datas.formatar(ms(2025, 12, 5), agora, zona))

    @Test
    fun hojePorExtenso() = assertEquals("TERÇA-FEIRA, 22 DE DEZEMBRO", Datas.hojePorExtenso(agora, zona))
}
