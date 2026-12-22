package io.github.ton06.caderno.dominio

import java.net.URI

/** Pedaço de texto de uma linha, com o estilo que a web aplicaria. */
data class Trecho(
    val texto: String,
    val negrito: Boolean = false,
    val italico: Boolean = false,
    val codigo: Boolean = false,
    val url: String? = null,
)

typealias Linha = List<Trecho>

sealed interface Bloco {
    data class Paragrafo(val linhas: List<Linha>) : Bloco
    data class Titulo(val nivel: Int, val texto: Linha) : Bloco
    data class Citacao(val linhas: List<Linha>) : Bloco
    data class Lista(val ordenada: Boolean, val itens: List<Linha>) : Bloco
    data class Codigo(val texto: String) : Bloco
    data object Regra : Bloco
}

/**
 * O mesmo subconjunto de Markdown do Caderno web (`renderNoteContent` em
 * `home-lab/memos-web/app.js`), para a nota sair igual nos dois lados.
 */
object Markdown {
    private val cerca = Regex("""^\s*```""")
    private val titulo = Regex("""^ {0,3}(#{1,3})\s+(.+)$""")
    private val regra = Regex("""^ {0,3}(?:-{3,}|\*{3,}|_{3,})\s*$""")
    private val citacao = Regex("""^ {0,3}>\s?""")
    private val item = Regex("""^ {0,3}([-+*]|\d+\.)\s+(.+)$""")
    private val inicioDeTitulo = Regex("""^ {0,3}#{1,3}\s+""")
    private val inicioDeItem = Regex("""^ {0,3}([-+*]|\d+\.)\s+""")

    private val codigoEmLinha = Regex("`([^`\n]+)`")
    private val link = Regex("""\[([^\]]+)\]\(([^)\s]+)\)""")
    private val enfase = Regex("""\*\*\*(.+?)\*\*\*|\*\*(.+?)\*\*|(?<!\*)\*([^*\n]+?)\*(?!\*)""")
    private val esquemasSeguros = setOf("http", "https", "mailto")

    fun analisar(conteudo: String): List<Bloco> {
        val linhas = conteudo.split("\n")
        val blocos = mutableListOf<Bloco>()
        var i = 0
        while (i < linhas.size) {
            val linha = linhas[i]
            if (linha.isBlank()) { i++; continue }

            if (cerca.containsMatchIn(linha)) {
                val codigo = mutableListOf<String>()
                i++
                while (i < linhas.size && !cerca.containsMatchIn(linhas[i])) codigo += linhas[i++]
                if (i < linhas.size) i++
                blocos += Bloco.Codigo(codigo.joinToString("\n"))
                continue
            }

            titulo.find(linha)?.let {
                blocos += Bloco.Titulo(it.groupValues[1].length, emLinha(it.groupValues[2]))
                i++
                return@let
            }?.also { continue }

            if (regra.matches(linha)) { blocos += Bloco.Regra; i++; continue }

            if (citacao.containsMatchIn(linha)) {
                val citadas = mutableListOf<Linha>()
                while (i < linhas.size && citacao.containsMatchIn(linhas[i])) {
                    citadas += emLinha(linhas[i].replaceFirst(citacao, ""))
                    i++
                }
                blocos += Bloco.Citacao(citadas)
                continue
            }

            item.find(linha)?.let { primeiro ->
                val ordenada = primeiro.groupValues[1].first().isDigit()
                val itens = mutableListOf<Linha>()
                while (i < linhas.size) {
                    val m = item.find(linhas[i]) ?: break
                    if (m.groupValues[1].first().isDigit() != ordenada) break
                    itens += emLinha(m.groupValues[2])
                    i++
                }
                blocos += Bloco.Lista(ordenada, itens)
            }?.also { continue }

            val paragrafo = mutableListOf<Linha>()
            while (i < linhas.size && linhas[i].isNotBlank() &&
                !cerca.containsMatchIn(linhas[i]) && !inicioDeTitulo.containsMatchIn(linhas[i]) &&
                !regra.matches(linhas[i]) && !citacao.containsMatchIn(linhas[i]) &&
                !inicioDeItem.containsMatchIn(linhas[i])
            ) {
                paragrafo += emLinha(linhas[i++])
            }
            blocos += Bloco.Paragrafo(paragrafo)
        }
        return blocos
    }

    /** Formatação dentro de uma linha: código, depois links, depois ênfase. */
    fun emLinha(texto: String): Linha {
        val saida = mutableListOf<Trecho>()
        var desde = 0
        for (m in codigoEmLinha.findAll(texto)) {
            saida += links(texto.substring(desde, m.range.first))
            saida += Trecho(m.groupValues[1], codigo = true)
            desde = m.range.last + 1
        }
        saida += links(texto.substring(desde))
        return saida.filter { it.texto.isNotEmpty() }
    }

    private fun links(texto: String): List<Trecho> {
        val saida = mutableListOf<Trecho>()
        var desde = 0
        for (m in link.findAll(texto)) {
            val url = m.groupValues[2]
            if (!seguro(url)) continue
            saida += enfase(texto.substring(desde, m.range.first), false, false)
            saida += Trecho(m.groupValues[1], url = url)
            desde = m.range.last + 1
        }
        saida += enfase(texto.substring(desde), false, false)
        return saida
    }

    private fun seguro(url: String): Boolean = runCatching {
        URI(url).scheme?.lowercase() in esquemasSeguros
    }.getOrDefault(false)

    private fun enfase(texto: String, negrito: Boolean, italico: Boolean): List<Trecho> {
        if (texto.isEmpty()) return emptyList()
        val saida = mutableListOf<Trecho>()
        var desde = 0
        for (m in enfase.findAll(texto)) {
            if (m.range.first > desde) saida += Trecho(texto.substring(desde, m.range.first), negrito, italico)
            val (ambos, forte, leve) = m.destructured
            saida += when {
                ambos.isNotEmpty() -> enfase(ambos, true, true)
                forte.isNotEmpty() -> enfase(forte, true, italico)
                else -> enfase(leve, negrito, true)
            }
            desde = m.range.last + 1
        }
        if (desde < texto.length) saida += Trecho(texto.substring(desde), negrito, italico)
        return saida
    }
}
