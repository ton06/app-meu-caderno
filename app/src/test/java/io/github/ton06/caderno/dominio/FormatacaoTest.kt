package io.github.ton06.caderno.dominio

import io.github.ton06.caderno.dominio.Formato.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Casos conferidos contra o `applyFormatting` de `home-lab/memos-web/app.js`. */
class FormatacaoTest {
    private fun aplicar(f: Formato, texto: String, inicio: Int, fim: Int = inicio, limite: Int = 20_000) =
        Formatacao.aplicar(f, texto, inicio, fim, limite)

    @Test
    fun negritoAlterna() {
        val uma = aplicar(NEGRITO, "abc", 1, 2)!!
        assertEquals(Edicao("a**b**c", 3, 4), uma)
        assertEquals(Edicao("abc", 1, 2), aplicar(NEGRITO, uma.texto, uma.inicio, uma.fim))
    }

    @Test
    fun italicoSemSelecaoDeixaCursorNoMeio() = assertEquals(Edicao("a**b", 2, 2), aplicar(ITALICO, "ab", 1))

    @Test
    fun codigoEmLinha() = assertEquals(Edicao("`x`", 1, 2), aplicar(CODIGO, "x", 0, 1))

    @Test
    fun titulos() {
        assertEquals(Edicao("# x", 0, 3), aplicar(TITULO_1, "x", 0))
        assertEquals(Edicao("x", 0, 1), aplicar(TITULO_1, "# x", 1))
        assertEquals(Edicao("## x", 0, 4), aplicar(TITULO_2, "# x", 1))
        assertEquals(Edicao("a\n### b", 2, 7), aplicar(TITULO_3, "a\nb", 2))
    }

    @Test
    fun citacaoEmDuasLinhas() {
        assertEquals(Edicao("> a\n> b", 0, 7), aplicar(CITACAO, "a\nb", 0, 3))
        assertEquals(Edicao("a\nb", 0, 3), aplicar(CITACAO, "> a\n> b", 0, 7))
    }

    @Test
    fun listaComMarcadoresMantemRecuo() = assertEquals(Edicao("  - a", 0, 5), aplicar(LISTA, "  a", 0))

    @Test
    fun listaNumeradaAlternaEPulaLinhaVazia() {
        val uma = aplicar(LISTA_NUMERADA, "a\n\nb", 0, 4)!!
        assertEquals(Edicao("1. a\n\n2. b", 0, 10), uma)
        assertEquals(Edicao("a\n\nb", 0, 4), aplicar(LISTA_NUMERADA, uma.texto, 0, uma.texto.length))
    }

    @Test
    fun separador() = assertEquals(Edicao("a\n---\nb", 2, 5), aplicar(SEPARADOR, "ab", 1))

    @Test
    fun linkComSelecao() = assertEquals(Edicao("[site](https://)", 15, 15), aplicar(LINK, "site", 0, 4))

    @Test
    fun linkSemSelecao() {
        val e = aplicar(LINK, "", 0)!!
        assertEquals("[texto do link](https://)", e.texto)
        assertEquals(e.texto.length - 1, e.inicio)
    }

    @Test
    fun blocoDeCodigoAlterna() {
        val uma = aplicar(BLOCO_DE_CODIGO, "x", 0, 1)!!
        assertEquals(Edicao("```\nx\n```", 4, 5), uma)
        assertEquals(Edicao("x", 0, 1), aplicar(BLOCO_DE_CODIGO, uma.texto, uma.inicio, uma.fim))
    }

    @Test
    fun limiteNaoDeixaPassar() {
        val texto = "a".repeat(19_999)
        assertNull(aplicar(NEGRITO, texto, texto.length))
        assertNull(aplicar(TITULO_1, texto, 0))
        assertEquals(Edicao("$texto*", 20_000, 20_000).texto.length, 20_000)
    }

    @Test
    fun removerNaoChecaLimite() {
        val texto = "**" + "a".repeat(19_996) + "**"
        assertEquals(19_996, aplicar(NEGRITO, texto, 2, 19_998)!!.texto.length)
    }
}
