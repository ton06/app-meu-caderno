package io.github.ton06.caderno.dominio

import java.text.Normalizer

object Lista {
    private val marcas = Regex("""\p{Mn}+""")

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD).replace(marcas, "").lowercase(Datas.PT_BR)

    /** Fixadas primeiro, depois as mais novas; só as que contêm a busca. */
    fun filtrar(notas: List<Nota>, busca: String): List<Nota> {
        val termo = normalizar(busca.trim())
        return notas
            .filter { termo.isEmpty() || normalizar(it.conteudo).contains(termo) }
            .sortedWith(compareByDescending<Nota> { it.fixada }.thenByDescending { it.criadaEm })
    }
}
