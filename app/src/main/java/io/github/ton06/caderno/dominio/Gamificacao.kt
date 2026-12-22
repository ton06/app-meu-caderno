package io.github.ton06.caderno.dominio

import org.json.JSONArray
import java.time.LocalDate
import java.time.ZoneId

/** Onde a presença e as conquistas vistas ficam (preferências no app, mapa no teste). */
interface Armazem {
    fun ler(chave: String): String?
    fun gravar(chave: String, valor: String)
}

enum class Metrica { NOTAS, PALAVRAS, MELHOR_ESCRITA, MELHOR_PRESENCA }

data class Conquista(val id: String, val icone: String, val titulo: String, val descricao: String, val metrica: Metrica, val meta: Int)

data class Nivel(val estrelas: Int, val titulo: String)

data class Estatisticas(
    val notas: Int,
    val palavras: Int,
    val diasComEscrita: Int,
    val sequenciaEscrita: Int,
    val melhorEscrita: Int,
    val diasDePresenca: Int,
    val sequenciaPresenca: Int,
    val melhorPresenca: Int,
) {
    fun valor(m: Metrica) = when (m) {
        Metrica.NOTAS -> notas
        Metrica.PALAVRAS -> palavras
        Metrica.MELHOR_ESCRITA -> melhorEscrita
        Metrica.MELHOR_PRESENCA -> melhorPresenca
    }
}

data class Avaliada(val conquista: Conquista, val valor: Int, val desbloqueada: Boolean, val faltam: Int, val progresso: Double)

data class NivelAtual(
    val numero: Int,
    val titulo: String,
    val estrelas: Int,
    val proximo: Nivel?,
    val faltamEstrelas: Int,
    val progresso: Double,
)

data class Resumo(
    val estatisticas: Estatisticas,
    val desbloqueadas: List<Avaliada>,
    val proximas: List<Avaliada>,
    val nivel: NivelAtual,
    val total: Int,
)

/**
 * Porta de `home-lab/memos-web/gamification.js`: a escrita vem das notas; a
 * presença (dias em que o app foi aberto) conta por aparelho.
 */
object Gamificacao {
    const val CHAVE_PRESENCA = "caderno-visit-days"
    const val CHAVE_VISTAS = "caderno-achievements-seen"
    const val MAX_DIAS = 400

    val CONQUISTAS = listOf(
        Conquista("first-note", "✏️", "Primeira página", "Escreva sua primeira nota.", Metrica.NOTAS, 1),
        Conquista("notes-10", "📒", "Caderno aberto", "Escreva 10 notas.", Metrica.NOTAS, 10),
        Conquista("notes-50", "📚", "Caderno cheio", "Escreva 50 notas.", Metrica.NOTAS, 50),
        Conquista("notes-100", "🏛️", "Biblioteca pessoal", "Escreva 100 notas.", Metrica.NOTAS, 100),
        Conquista("words-1000", "🖋️", "Mil palavras", "Some 1.000 palavras nas suas notas.", Metrica.PALAVRAS, 1000),
        Conquista("words-10000", "📜", "Manuscrito", "Some 10.000 palavras nas suas notas.", Metrica.PALAVRAS, 10000),
        Conquista("writing-3", "🔥", "Pegando o ritmo", "Escreva 3 dias seguidos.", Metrica.MELHOR_ESCRITA, 3),
        Conquista("writing-7", "🗓️", "Semana de escrita", "Escreva 7 dias seguidos.", Metrica.MELHOR_ESCRITA, 7),
        Conquista("writing-15", "🏅", "Quinze dias de escrita", "Escreva 15 dias seguidos.", Metrica.MELHOR_ESCRITA, 15),
        Conquista("writing-30", "🏆", "Um mês de escrita", "Escreva 30 dias seguidos.", Metrica.MELHOR_ESCRITA, 30),
        Conquista("visit-7", "🌟", "Uma semana de presença", "Abra o Caderno 7 dias seguidos.", Metrica.MELHOR_PRESENCA, 7),
        Conquista("visit-30", "💫", "Presença de ouro", "Abra o Caderno 30 dias seguidos.", Metrica.MELHOR_PRESENCA, 30),
    )

    /** Uma estrela por conquista; o nível sobe pelas estrelas acumuladas. */
    val NIVEIS = listOf(
        Nivel(0, "Aprendiz"), Nivel(1, "Rabiscador"), Nivel(3, "Cronista"),
        Nivel(5, "Contista"), Nivel(8, "Escritor"), Nivel(11, "Autor consagrado"),
    )

    private val formatoDeDia = Regex("""^\d{4}-\d{2}-\d{2}$""")
    private val palavra = Regex("""[\p{L}\p{N}]+(?:['’-][\p{L}\p{N}]+)*""")

    private fun diasUnicos(chaves: List<String>): List<String> = chaves.filter { formatoDeDia.matches(it) }.distinct().sorted()

    // `toEpochDay` conta dias de calendário, sem horário de verão no caminho.
    private fun numero(chave: String) = LocalDate.parse(chave).toEpochDay()

    fun maiorSequencia(chaves: List<String>): Int {
        val dias = diasUnicos(chaves).map(::numero)
        var melhor = 0
        var atual = 0
        dias.forEachIndexed { i, d ->
            atual = if (i > 0 && d - dias[i - 1] == 1L) atual + 1 else 1
            melhor = maxOf(melhor, atual)
        }
        return melhor
    }

    /** Continua viva até o fim de hoje: quem escreveu ontem não perde de manhã. */
    fun sequenciaAtual(chaves: List<String>, hoje: LocalDate): Int {
        val dias = diasUnicos(chaves).map(::numero).toSet()
        var cursor = hoje.toEpochDay()
        if (cursor !in dias) cursor--
        var n = 0
        while (cursor in dias) { n++; cursor-- }
        return n
    }

    fun contarPalavras(texto: String): Int = palavra.findAll(texto).count()

    fun estatisticas(notas: List<Nota>, presenca: List<String>, hoje: LocalDate, zona: ZoneId): Estatisticas {
        val escrita = diasUnicos(notas.map { Calendario.diaDe(it.criadaEm, zona).toString() })
        val visitas = diasUnicos(presenca)
        return Estatisticas(
            notas = notas.size,
            palavras = notas.sumOf { contarPalavras(it.conteudo) },
            diasComEscrita = escrita.size,
            sequenciaEscrita = sequenciaAtual(escrita, hoje),
            melhorEscrita = maiorSequencia(escrita),
            diasDePresenca = visitas.size,
            sequenciaPresenca = sequenciaAtual(visitas, hoje),
            melhorPresenca = maiorSequencia(visitas),
        )
    }

    fun avaliar(e: Estatisticas): List<Avaliada> = CONQUISTAS.map { c ->
        val valor = maxOf(0, e.valor(c.metrica))
        val ok = valor >= c.meta
        Avaliada(c, minOf(valor, c.meta), ok, if (ok) 0 else c.meta - valor, minOf(1.0, valor.toDouble() / c.meta))
    }

    fun nivel(estrelas: Int): NivelAtual {
        val i = NIVEIS.indexOfLast { estrelas >= it.estrelas }.coerceAtLeast(0)
        val atual = NIVEIS[i]
        val proximo = NIVEIS.getOrNull(i + 1)
        return NivelAtual(
            numero = i + 1, titulo = atual.titulo, estrelas = estrelas, proximo = proximo,
            faltamEstrelas = proximo?.let { it.estrelas - estrelas } ?: 0,
            progresso = proximo?.let { (estrelas - atual.estrelas).toDouble() / (it.estrelas - atual.estrelas) } ?: 1.0,
        )
    }

    /** Próximas = bloqueadas, as mais perto de sair primeiro. */
    fun resumir(notas: List<Nota>, presenca: List<String>, hoje: LocalDate, zona: ZoneId): Resumo {
        val e = estatisticas(notas, presenca, hoje, zona)
        val todas = avaliar(e)
        val feitas = todas.filter { it.desbloqueada }
        val proximas = todas.filterNot { it.desbloqueada }
            .sortedWith(compareByDescending<Avaliada> { it.progresso }.thenBy { it.faltam })
        return Resumo(e, feitas, proximas, nivel(feitas.size), CONQUISTAS.size)
    }

    private fun lerLista(a: Armazem, chave: String): List<String> = runCatching {
        val lista = JSONArray(a.ler(chave) ?: "[]")
        (0 until lista.length()).mapNotNull { lista.opt(it) as? String }
    }.getOrDefault(emptyList())

    fun registrarPresenca(a: Armazem, hoje: LocalDate): List<String> {
        val dias = diasUnicos(lerLista(a, CHAVE_PRESENCA) + hoje.toString()).takeLast(MAX_DIAS)
        a.gravar(CHAVE_PRESENCA, JSONArray(dias).toString())
        return dias
    }

    fun lerPresenca(a: Armazem): List<String> = diasUnicos(lerLista(a, CHAVE_PRESENCA))

    fun lerVistas(a: Armazem): List<String> = lerLista(a, CHAVE_VISTAS)

    /** Desbloqueadas ainda não vistas; na primeira vez (sem registro), nada é "nova". */
    fun novasConquistas(a: Armazem, desbloqueadas: List<String>): List<String> {
        val bruto = a.ler(CHAVE_VISTAS)
        val vistas = lerLista(a, CHAVE_VISTAS).toSet()
        val novas = if (bruto == null) emptyList() else desbloqueadas.filterNot { it in vistas }
        a.gravar(CHAVE_VISTAS, JSONArray((vistas + desbloqueadas).toList()).toString())
        return novas
    }
}
