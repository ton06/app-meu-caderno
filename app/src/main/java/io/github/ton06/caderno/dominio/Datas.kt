package io.github.ton06.caderno.dominio

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Datas {
    val PT_BR: Locale = Locale.forLanguageTag("pt-BR")
    private val dataEHora = DateTimeFormatter.ofPattern("d 'de' MMM 'de' yyyy 'às' HH:mm", PT_BR)
    private val extenso = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", PT_BR)

    /** Data e hora completas, como "22 de dez. de 2026 às 14:35" (funcionalidade 002, P10). */
    fun formatar(instante: Long, zona: ZoneId = ZoneId.systemDefault()): String =
        dataEHora.format(Instant.ofEpochMilli(instante).atZone(zona))

    fun hojePorExtenso(agora: Long, zona: ZoneId = ZoneId.systemDefault()): String =
        extenso.format(Instant.ofEpochMilli(agora).atZone(zona)).uppercase(PT_BR)
}
