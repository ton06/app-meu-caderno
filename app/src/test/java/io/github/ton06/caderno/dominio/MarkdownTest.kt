package io.github.ton06.caderno.dominio

import org.junit.Assert.assertEquals
import org.junit.Test

class MarkdownTest {
    private fun texto(t: String, negrito: Boolean = false, italico: Boolean = false) =
        Trecho(t, negrito = negrito, italico = italico)

    @Test
    fun negritoItalicoECodigo() {
        val blocos = Markdown.analisar("**a** *b* ***c*** `d`")
        assertEquals(
            listOf(
                Bloco.Paragrafo(
                    listOf(
                        listOf(
                            texto("a", negrito = true), texto(" "), texto("b", italico = true), texto(" "),
                            texto("c", negrito = true, italico = true), texto(" "), Trecho("d", codigo = true),
                        ),
                    ),
                ),
            ),
            blocos,
        )
    }

    @Test
    fun soLinksSegurosViramLink() {
        val linhas = (Markdown.analisar("[x](javascript:alert(1)) [y](https://a.b/c) [m](mailto:a@b.c)").single() as Bloco.Paragrafo).linhas
        val trechos = linhas.single()
        assertEquals(
            listOf(
                Trecho("[x](javascript:alert(1)) "), Trecho("y", url = "https://a.b/c"),
                Trecho(" "), Trecho("m", url = "mailto:a@b.c"),
            ),
            trechos,
        )
    }

    @Test
    fun negritoComItalicoDentro() {
        val trechos = (Markdown.analisar("**a *b* c**").single() as Bloco.Paragrafo).linhas.single()
        assertEquals(
            listOf(texto("a ", negrito = true), texto("b", negrito = true, italico = true), texto(" c", negrito = true)),
            trechos,
        )
    }

    @Test
    fun codigoNaoFormata() {
        val trechos = (Markdown.analisar("`**x**`").single() as Bloco.Paragrafo).linhas.single()
        assertEquals(listOf(Trecho("**x**", codigo = true)), trechos)
    }

    @Test
    fun blocos() {
        val blocos = Markdown.analisar(
            """
            # Um
            ## Dois
            ### Três
            #### Quatro

            > citação
            > segunda
            - item a
            - item b
            1. primeiro
            2. segundo
            ---
            ```
            código **cru**
            ```
            linha 1
            linha 2
            """.trimIndent(),
        )
        assertEquals(Bloco.Titulo(1, listOf(texto("Um"))), blocos[0])
        assertEquals(Bloco.Titulo(2, listOf(texto("Dois"))), blocos[1])
        assertEquals(Bloco.Titulo(3, listOf(texto("Três"))), blocos[2])
        assertEquals(Bloco.Paragrafo(listOf(listOf(texto("#### Quatro")))), blocos[3])
        assertEquals(Bloco.Citacao(listOf(listOf(texto("citação")), listOf(texto("segunda")))), blocos[4])
        assertEquals(Bloco.Lista(false, listOf(listOf(texto("item a")), listOf(texto("item b")))), blocos[5])
        assertEquals(Bloco.Lista(true, listOf(listOf(texto("primeiro")), listOf(texto("segundo")))), blocos[6])
        assertEquals(Bloco.Regra, blocos[7])
        assertEquals(Bloco.Codigo("código **cru**"), blocos[8])
        assertEquals(Bloco.Paragrafo(listOf(listOf(texto("linha 1")), listOf(texto("linha 2")))), blocos[9])
        assertEquals(10, blocos.size)
    }

    @Test
    fun blocoDeCodigoSemFechamento() {
        assertEquals(listOf(Bloco.Codigo("a\nb")), Markdown.analisar("```\na\nb"))
    }

    @Test
    fun textoVazio() {
        assertEquals(emptyList<Bloco>(), Markdown.analisar("  \n\n"))
    }
}
