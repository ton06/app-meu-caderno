package io.github.ton06.caderno.dominio

const val LIMITE_DA_NOTA = 20_000

enum class Formato(val rotulo: String, val simbolo: String) {
    NEGRITO("Negrito", "B"),
    ITALICO("Itálico", "I"),
    CODIGO("Código em linha", "</>"),
    TITULO_1("Título grande", "H1"),
    TITULO_2("Título médio", "H2"),
    TITULO_3("Título pequeno", "H3"),
    CITACAO("Citação", "❝"),
    LISTA("Lista com marcadores", "•≡"),
    LISTA_NUMERADA("Lista numerada", "1≡"),
    BLOCO_DE_CODIGO("Bloco de código", "{ }"),
    LINK("Inserir link", "↗"),
    SEPARADOR("Separador", "—"),
}

/** Texto e seleção depois de uma formatação. */
data class Edicao(val texto: String, val inicio: Int, val fim: Int)

/** Porta do `applyFormatting` da web; devolve `null` quando passaria do limite. */
object Formatacao {
    private val prefixos = mapOf(
        Formato.TITULO_1 to (Regex("""^ {0,3}#\s+""") to "# "),
        Formato.TITULO_2 to (Regex("""^ {0,3}##\s+""") to "## "),
        Formato.TITULO_3 to (Regex("""^ {0,3}###\s+""") to "### "),
        Formato.CITACAO to (Regex("""^ {0,3}>\s?""") to "> "),
        Formato.LISTA to (Regex("""^ {0,3}[-+*]\s+""") to "- "),
        Formato.LISTA_NUMERADA to (Regex("""^ {0,3}\d+\.\s+""") to ""),
    )
    private val qualquerTitulo = Regex("""^ {0,3}#{1,3}\s+""")
    private val recuo = Regex("""^ {0,3}""")

    fun aplicar(formato: Formato, texto: String, inicio: Int, fim: Int, limite: Int = LIMITE_DA_NOTA): Edicao? {
        val selecionado = texto.substring(inicio, fim)
        fun trocar(novo: String, selInicio: Int = 0, selFim: Int = novo.length): Edicao? {
            if (texto.length - selecionado.length + novo.length > limite) return null
            return Edicao(texto.replaceRange(inicio, fim, novo), inicio + selInicio, inicio + selFim)
        }

        prefixos[formato]?.let { (padrao, prefixo) -> return emLinhas(formato, padrao, prefixo, texto, inicio, fim, limite) }

        return when (formato) {
            Formato.SEPARADOR -> trocar("\n---\n", 1, 4)
            Formato.LINK -> {
                val rotulo = selecionado.ifEmpty { "texto do link" }
                val cursor = rotulo.length + 3 + "https://".length
                trocar("[$rotulo](https://)", cursor, cursor)
            }
            Formato.BLOCO_DE_CODIGO -> {
                val embrulhado = inicio != fim && inicio >= 4 &&
                    texto.substring(inicio - 4, inicio) == "```\n" &&
                    texto.length >= fim + 4 && texto.substring(fim, fim + 4) == "\n```"
                if (embrulhado) {
                    Edicao(texto.replaceRange(inicio - 4, fim + 4, selecionado), inicio - 4, inicio - 4 + selecionado.length)
                } else {
                    trocar("```\n$selecionado\n```", 4, 4 + selecionado.length)
                }
            }
            else -> {
                val marca = when (formato) {
                    Formato.NEGRITO -> "**"
                    Formato.ITALICO -> "*"
                    else -> "`"
                }
                fun contar(desde: Int, passo: Int): Int {
                    var n = 0
                    while (texto.getOrNull(desde + n * passo) == marca[0]) n++
                    return n
                }
                val remover = if (contar(inicio - 1, -1) >= marca.length && contar(fim, 1) >= marca.length) marca.length else 0
                if (inicio != fim && remover > 0) {
                    Edicao(
                        texto.replaceRange(inicio - remover, fim + remover, selecionado),
                        inicio - remover, inicio - remover + selecionado.length,
                    )
                } else {
                    trocar("$marca$selecionado$marca", marca.length, marca.length + selecionado.length)
                }
            }
        }
    }

    private fun inserirDepoisDoRecuo(linha: String, prefixo: String): String {
        val r = recuo.find(linha)?.value.orEmpty()
        return r + prefixo + linha.substring(r.length)
    }

    private fun emLinhas(
        formato: Formato, padrao: Regex, prefixo: String, texto: String, inicio: Int, fim: Int, limite: Int,
    ): Edicao? {
        val comeco = if (inicio == 0) 0 else texto.lastIndexOf('\n', inicio - 1) + 1
        val proxima = texto.indexOf('\n', fim)
        val final = if (proxima == -1) texto.length else proxima
        val linhas = texto.substring(comeco, final).split("\n")
        val tirar = linhas.all { it.isBlank() || padrao.containsMatchIn(it) }
        var numero = 1
        val novas = linhas.map { linha ->
            when {
                linha.isBlank() -> linha
                tirar -> linha.replaceFirst(padrao, "")
                formato in setOf(Formato.TITULO_1, Formato.TITULO_2, Formato.TITULO_3) ->
                    prefixo + linha.replaceFirst(qualquerTitulo, "")
                formato == Formato.LISTA_NUMERADA ->
                    if (padrao.containsMatchIn(linha)) linha else inserirDepoisDoRecuo(linha, "${numero++}. ")
                else -> if (padrao.containsMatchIn(linha)) linha else inserirDepoisDoRecuo(linha, prefixo)
            }
        }
        val novo = novas.joinToString("\n")
        if (texto.length - (final - comeco) + novo.length > limite) return null
        return Edicao(texto.replaceRange(comeco, final, novo), comeco, comeco + novo.length)
    }
}
