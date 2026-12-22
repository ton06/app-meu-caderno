package io.github.ton06.caderno.dominio

import org.junit.Assert.assertEquals
import org.junit.Test

class ListaTest {
    private fun nota(id: String, conteudo: String = id, fixada: Boolean = false, criadaEm: Long = 0) =
        Nota(id = id, conteudo = conteudo, fixada = fixada, criadaEm = criadaEm, atualizadaEm = criadaEm)

    private val notas = listOf(
        nota("velha", criadaEm = 1),
        nota("nova", criadaEm = 3),
        nota("fixa", fixada = true, criadaEm = 2),
        nota("acento", conteudo = "Ação rápida", criadaEm = 0),
    )

    @Test
    fun fixadasPrimeiroDepoisMaisNovas() {
        assertEquals(listOf("fixa", "nova", "velha", "acento"), Lista.filtrar(notas, Filtro.TODAS, "").map { it.id })
    }

    @Test
    fun soFixadas() {
        assertEquals(listOf("fixa"), Lista.filtrar(notas, Filtro.FIXADAS, "").map { it.id })
    }

    @Test
    fun buscaIgnoraMaiusculasEAcentos() {
        assertEquals(listOf("acento"), Lista.filtrar(notas, Filtro.TODAS, "  ACAO ").map { it.id })
        assertEquals(emptyList<String>(), Lista.filtrar(notas, Filtro.FIXADAS, "acao").map { it.id })
    }
}
