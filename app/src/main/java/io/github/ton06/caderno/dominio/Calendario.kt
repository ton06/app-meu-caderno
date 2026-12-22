package io.github.ton06.caderno.dominio

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Regras do calendário da web (`renderCalendar` e `renderCalendarDay`). */
object Calendario {
    private val mes = DateTimeFormatter.ofPattern("LLLL 'de' yyyy", Datas.PT_BR)
    private val dia = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Datas.PT_BR)

    /** Células do mês, a semana começando na segunda; `null` fora do mês. */
    fun grade(m: YearMonth): List<LocalDate?> {
        val deslocamento = m.atDay(1).dayOfWeek.value - 1
        val total = (deslocamento + m.lengthOfMonth() + 6) / 7 * 7
        return (0 until total).map { i ->
            val d = i - deslocamento + 1
            if (d in 1..m.lengthOfMonth()) m.atDay(d) else null
        }
    }

    fun diaDe(instante: Long, zona: ZoneId): LocalDate = Instant.ofEpochMilli(instante).atZone(zona).toLocalDate()

    fun contagem(notas: List<Nota>, zona: ZoneId): Map<LocalDate, Int> =
        notas.groupingBy { diaDe(it.criadaEm, zona) }.eachCount()

    fun doDia(notas: List<Nota>, d: LocalDate, busca: String, zona: ZoneId): List<Nota> {
        val termo = Lista.normalizar(busca.trim())
        return notas
            .filter { diaDe(it.criadaEm, zona) == d }
            .filter { termo.isEmpty() || Lista.normalizar(it.conteudo).contains(termo) }
            .sortedByDescending { it.criadaEm }
    }

    fun tituloDoMes(m: YearMonth): String = mes.format(m).replaceFirstChar { it.titlecase(Datas.PT_BR) }

    fun tituloDoDia(d: LocalDate): String = dia.format(d)

    fun contagemTexto(n: Int): String = when (n) {
        0 -> ""
        1 -> "1 nota"
        else -> "$n notas"
    }

    fun vazio(busca: String): String =
        if (busca.isNotBlank()) "Nenhuma nota deste dia corresponde à busca." else "Nenhuma nota neste dia."
}
