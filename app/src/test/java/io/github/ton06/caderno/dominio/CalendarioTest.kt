package io.github.ton06.caderno.dominio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime

class CalendarioTest {
    private val zona = ZoneId.of("America/Sao_Paulo")
    private fun ms(dia: Int, hora: Int = 12, mes: Int = 12) =
        ZonedDateTime.of(2026, mes, dia, hora, 0, 0, 0, zona).toInstant().toEpochMilli()
    private fun nota(id: String, criadaEm: Long, conteudo: String = id) = Nota(id, conteudo, false, criadaEm, criadaEm)

    @Test
    fun gradeComecaNaSegunda() {
        val grade = Calendario.grade(YearMonth.of(2026, 12))
        assertEquals(35, grade.size)
        assertNull(grade[0]) // 1º de dezembro de 2026 é terça
        assertEquals(LocalDate.of(2026, 12, 1), grade[1])
        assertEquals(LocalDate.of(2026, 12, 31), grade[31])
        assertNull(grade[34])
    }

    @Test
    fun mesQueComecaNaSegundaNaoTemVazioNoInicio() {
        val grade = Calendario.grade(YearMonth.of(2026, 6)) // 1º de junho de 2026 é segunda
        assertEquals(LocalDate.of(2026, 6, 1), grade[0])
        assertEquals(35, grade.size)
    }

    @Test
    fun contagemPorDiaDeCriacaoNoFusoDoAparelho() {
        val notas = listOf(nota("a", ms(5, 1)), nota("b", ms(5, 23)), nota("c", ms(6)))
        assertEquals(mapOf(LocalDate.of(2026, 12, 5) to 2, LocalDate.of(2026, 12, 6) to 1), Calendario.contagem(notas, zona))
    }

    @Test
    fun notasDoDiaComBusca() {
        val notas = listOf(nota("a", ms(5, 9), "Mercado"), nota("b", ms(5, 18), "farmácia"), nota("c", ms(6), "mercado"))
        val dia = LocalDate.of(2026, 12, 5)
        assertEquals(listOf("b", "a"), Calendario.doDia(notas, dia, "", zona).map { it.id })
        assertEquals(listOf("a"), Calendario.doDia(notas, dia, "MERCADO", zona).map { it.id })
        assertEquals(listOf("b"), Calendario.doDia(notas, dia, "farmacia", zona).map { it.id })
    }

    @Test
    fun textos() {
        assertEquals("Dezembro de 2026", Calendario.tituloDoMes(YearMonth.of(2026, 12)))
        assertEquals("terça-feira, 22 de dezembro", Calendario.tituloDoDia(LocalDate.of(2026, 12, 22)))
        assertEquals("", Calendario.contagemTexto(0))
        assertEquals("1 nota", Calendario.contagemTexto(1))
        assertEquals("2 notas", Calendario.contagemTexto(2))
        assertEquals("Nenhuma nota neste dia.", Calendario.vazio(""))
        assertEquals("Nenhuma nota deste dia corresponde à busca.", Calendario.vazio("x"))
    }
}
