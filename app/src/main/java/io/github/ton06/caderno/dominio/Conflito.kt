package io.github.ton06.caderno.dominio

const val TAG_DE_CONFLITO = "#cópia-em-conflito"

/** Texto da cópia de conflito: acrescenta a tag só se o texto ainda não a tem. */
fun textoDaCopia(conteudo: String): String =
    if (conteudo.trimEnd().endsWith(TAG_DE_CONFLITO)) conteudo else "${conteudo.trimEnd()}\n\n$TAG_DE_CONFLITO"
