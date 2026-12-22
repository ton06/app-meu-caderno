package io.github.ton06.caderno.dominio

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Datas {
    val PT_BR: Locale = Locale.forLanguageTag("pt-BR")
    private val hora = DateTimeFormatter.ofPattern("HH:mm", PT_BR)
    private val diaMes = DateTimeFormatter.ofPattern("d 'de' MMM", PT_BR)
    private val diaMesAno = DateTimeFormatter.ofPattern("d 'de' MMM 'de' yyyy", PT_BR)
    private val extenso = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", PT_BR)

    /** Como o `formatDate` da web: hora hoje, dia e mês neste ano, com ano nos outros. */
    fun formatar(instante: Long?, agora: Long, zona: ZoneId = ZoneId.systemDefault()): String {
        if (instante == null) return "Agora mesmo"
        val data = Instant.ofEpochMilli(instante).atZone(zona)
        val hoje = Instant.ofEpochMilli(agora).atZone(zona)
        return when {
            data.toLocalDate() == hoje.toLocalDate() -> hora.format(data)
            data.year == hoje.year -> diaMes.format(data)
            else -> diaMesAno.format(data)
        }
    }

    fun hojePorExtenso(agora: Long, zona: ZoneId = ZoneId.systemDefault()): String =
        extenso.format(Instant.ofEpochMilli(agora).atZone(zona)).uppercase(PT_BR)
}
