package io.github.ton06.caderno.dominio

/**
 * Tema escolhido. O nome do item é gravado nas preferências: não renomear.
 * [pauta] é o que o tema impõe ao papel de carta; nulo deixa valer a opção.
 */
enum class Tema(val rotulo: String, val escuro: Boolean = false, val pauta: Boolean? = null) {
    SISTEMA("Sistema"),
    CLARO("Claro"),
    ESCURO("Escuro", escuro = true),
    PRETO("Preto", escuro = true),
    ROSA("Rosa"),
    LAVANDA("Lavanda"),
    OCEANO("Oceano"),
    POR_DO_SOL("Pôr do sol"),
    MENTA("Menta"),
    PESSEGO("Pêssego"),
    AZUL_BEBE("Azul-bebê"),
    DIARIO_DE_PAPEL("Diário de papel", pauta = true),
    PAPEL_ANTIGO("Papel antigo", pauta = false),
    ;

    /** "Sistema" acompanha o modo escuro do Android (sabatina 08, P1). */
    fun efetivo(sistemaEscuro: Boolean): Tema = when {
        this != SISTEMA -> this
        sistemaEscuro -> ESCURO
        else -> CLARO
    }
}

/** Onde um plano de fundo é aplicado, como na web: a página toda ou só o editor. */
enum class Alvo(val de: String, val em: String) { PAGINA("da página", "na página"), EDITOR("do editor", "no editor") }
