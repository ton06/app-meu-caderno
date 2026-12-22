package io.github.ton06.caderno.dominio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** Porta de `home-lab/caderno/test_gamification.mjs`, caso a caso. */
class GamificacaoTest {
    private val zona = ZoneId.of("America/Sao_Paulo")

    private class ArmazemEmMemoria : Armazem {
        val dados = mutableMapOf<String, String>()
        override fun ler(chave: String) = dados[chave]
        override fun gravar(chave: String, valor: String) { dados[chave] = valor }
    }

    private fun notaEm(ano: Int, mes: Int, dia: Int, conteudo: String = "uma nota"): Nota {
        val t = ZonedDateTime.of(ano, mes, dia, 21, 30, 0, 0, zona).toInstant().toEpochMilli()
        return Nota("$ano-$mes-$dia-${conteudo.hashCode()}-${Math.random()}", conteudo, false, t, t)
    }

    private fun d(ano: Int, mes: Int, dia: Int) = LocalDate.of(ano, mes, dia)

    @Test
    fun sequenciaMaisLongaIgnoraRepetidosEBuracos() {
        val dias = listOf("2026-12-01", "2026-12-02", "2026-12-02", "2026-12-03", "2026-12-05", "2026-12-06")
        assertEquals(3, Gamificacao.maiorSequencia(dias))
        assertEquals(0, Gamificacao.maiorSequencia(emptyList()))
    }

    @Test
    fun sequenciaAtualSegueVivaAteOFimDeHojeEQuebraComUmDiaSem() {
        val dias = listOf("2026-12-16", "2026-12-17", "2026-12-18")
        assertEquals(3, Gamificacao.sequenciaAtual(dias, d(2026, 12, 18)))
        assertEquals(3, Gamificacao.sequenciaAtual(dias, d(2026, 12, 19)))
        assertEquals(0, Gamificacao.sequenciaAtual(dias, d(2026, 12, 20)))
    }

    @Test
    fun sequenciaAtravessaAViradaDoMesEDoHorarioDeVerao() {
        assertEquals(3, Gamificacao.maiorSequencia(listOf("2026-10-31", "2026-11-01", "2026-11-02")))
    }

    @Test
    fun notaDaNoiteContaNoDiaLocalNaoEmUtc() {
        val e = Gamificacao.estatisticas(listOf(notaEm(2026, 12, 18)), emptyList(), d(2026, 12, 18), zona)
        assertEquals(1, e.sequenciaEscrita)
        assertEquals(1, e.diasComEscrita)
    }

    @Test
    fun contaPalavrasComAcentoNumeroEHifen() {
        assertEquals(6, Gamificacao.contarPalavras("Olá, mundo! Guarda-chuva em 2026 — ação."))
        assertEquals(0, Gamificacao.contarPalavras(""))
    }

    @Test
    fun quinzeDiasSeguidosDesbloqueiamQuinzeDiasDeEscrita() {
        val notas = (1..15).map { notaEm(2026, 12, it) }
        val r = Gamificacao.resumir(notas, emptyList(), d(2026, 12, 15), zona)
        val ids = r.desbloqueadas.map { it.conquista.id }
        assertTrue("writing-15" in ids)
        assertTrue("writing-30" !in ids)
        val mes = r.proximas.first { it.conquista.id == "writing-30" }
        assertEquals(15, mes.faltam)
        assertEquals(0.5, mes.progresso, 1e-9)
    }

    @Test
    fun seteDiasSeguidosAbrindoOAppDaoAEstrelinhaDaSemana() {
        val visitas = (10..16).map { "2026-12-$it" }
        val r = Gamificacao.resumir(emptyList(), visitas, d(2026, 12, 16), zona)
        assertTrue(r.desbloqueadas.any { it.conquista.id == "visit-7" })
        assertEquals(7, r.estatisticas.sequenciaPresenca)
        assertEquals(1, r.nivel.estrelas)
    }

    @Test
    fun nivelSobePelasEstrelasEInformaQuantasFaltam() {
        assertEquals("Aprendiz" to 1, Gamificacao.nivel(0).let { it.titulo to it.faltamEstrelas })
        assertEquals("Cronista", Gamificacao.nivel(4).titulo)
        assertEquals(1, Gamificacao.nivel(4).faltamEstrelas)
        val topo = Gamificacao.nivel(Gamificacao.CONQUISTAS.size)
        assertEquals("Autor consagrado", topo.titulo)
        assertNull(topo.proximo)
        assertEquals(1.0, topo.progresso, 1e-9)
    }

    @Test
    fun proximasConquistasVemOrdenadasPelaMaisPertoDeSair() {
        val notas = (1..9).map { notaEm(2026, 12, 1, "uma nota $it") }
        val primeira = Gamificacao.resumir(notas, emptyList(), d(2026, 12, 1), zona).proximas.first()
        assertEquals("notes-10", primeira.conquista.id)
        assertEquals(1, primeira.faltam)
    }

    @Test
    fun presencaGravaUmDiaPorDataELimitaOHistorico() {
        val a = ArmazemEmMemoria()
        Gamificacao.registrarPresenca(a, d(2026, 12, 18))
        Gamificacao.registrarPresenca(a, d(2026, 12, 18))
        assertEquals(listOf("2026-12-18"), Gamificacao.lerPresenca(a))
        val antigos = (0 until 500).map { d(2024, 1, 1).plusDays(it.toLong()).toString() }
        a.gravar(Gamificacao.CHAVE_PRESENCA, org.json.JSONArray(antigos).toString())
        assertEquals(Gamificacao.MAX_DIAS, Gamificacao.registrarPresenca(a, d(2026, 12, 18)).size)
        a.gravar(Gamificacao.CHAVE_PRESENCA, "{quebrado")
        assertEquals(listOf("2026-12-18"), Gamificacao.registrarPresenca(a, d(2026, 12, 18)))
    }

    @Test
    fun conquistaNovaSoApareceUmaVezENaoNaPrimeiraAbertura() {
        val a = ArmazemEmMemoria()
        assertEquals(emptyList<String>(), Gamificacao.novasConquistas(a, listOf("first-note")))
        assertEquals(listOf("notes-10"), Gamificacao.novasConquistas(a, listOf("first-note", "notes-10")))
        assertEquals(emptyList<String>(), Gamificacao.novasConquistas(a, listOf("first-note", "notes-10")))
    }

    @Test
    fun todaConquistaTemIdUnicoEMetaPositiva() {
        assertEquals(Gamificacao.CONQUISTAS.size, Gamificacao.CONQUISTAS.map { it.id }.toSet().size)
        assertEquals(12, Gamificacao.CONQUISTAS.size)
        Gamificacao.CONQUISTAS.forEach { assertTrue(it.id, it.meta > 0) }
    }
}
