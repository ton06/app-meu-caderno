package io.github.ton06.caderno.dominio

import org.junit.Assert.assertEquals
import org.junit.Test

class TemaTest {
    @Test
    fun trezeOpcoesNaOrdemDaTela() = assertEquals(
        listOf(
            "Sistema", "Claro", "Escuro", "Preto", "Rosa", "Lavanda", "Oceano", "Pôr do sol",
            "Menta", "Pêssego", "Azul-bebê", "Diário de papel", "Papel antigo",
        ),
        Tema.entries.map { it.rotulo },
    )

    /** Gravados pela 0.1.0: renomear qualquer um trocaria o tema de quem atualiza. */
    @Test
    fun nomesDaVersaoAnteriorContinuam() =
        assertEquals(listOf(Tema.SISTEMA, Tema.CLARO, Tema.ESCURO), listOf("SISTEMA", "CLARO", "ESCURO").map(Tema::valueOf))

    @Test
    fun sistemaSegueOTelefoneEOsOutrosNao() {
        assertEquals(Tema.ESCURO, Tema.SISTEMA.efetivo(sistemaEscuro = true))
        assertEquals(Tema.CLARO, Tema.SISTEMA.efetivo(sistemaEscuro = false))
        assertEquals(Tema.ROSA, Tema.ROSA.efetivo(sistemaEscuro = true))
    }

    @Test
    fun soOsTemasDePapelMandamNaPauta() {
        assertEquals(true, Tema.DIARIO_DE_PAPEL.pauta)
        assertEquals(false, Tema.PAPEL_ANTIGO.pauta)
        assertEquals(setOf<Boolean?>(null), (Tema.entries - Tema.DIARIO_DE_PAPEL - Tema.PAPEL_ANTIGO).map { it.pauta }.toSet())
    }

    @Test
    fun escuros() = assertEquals(listOf(Tema.ESCURO, Tema.PRETO), Tema.entries.filter { it.escuro })
}
