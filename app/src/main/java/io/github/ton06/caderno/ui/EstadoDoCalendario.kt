package io.github.ton06.caderno.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Mês e dia escolhidos no calendário; estado de tela, guardado com `remember`. */
class EstadoDoCalendario(
    private val relogio: () -> Long = System::currentTimeMillis,
    val zona: ZoneId = ZoneId.systemDefault(),
) {
    private fun hoje(): LocalDate = Instant.ofEpochMilli(relogio()).atZone(zona).toLocalDate()

    private val _mes = MutableStateFlow(YearMonth.from(hoje()))
    val mes: StateFlow<YearMonth> = _mes
    private val _dia = MutableStateFlow(hoje())
    val dia: StateFlow<LocalDate> = _dia

    /** Como `moveCalendarMonth` da web: trocar de mês seleciona o dia 1. */
    fun mover(meses: Long) {
        val novo = _mes.value.plusMonths(meses)
        _mes.value = novo
        _dia.value = novo.atDay(1)
    }

    fun irParaHoje() {
        _mes.value = YearMonth.from(hoje())
        _dia.value = hoje()
    }

    fun selecionar(d: LocalDate) { _dia.value = d }

    fun ehHoje(d: LocalDate) = d == hoje()
}
