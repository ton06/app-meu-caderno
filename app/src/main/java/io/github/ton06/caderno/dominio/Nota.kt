package io.github.ton06.caderno.dominio

/** Uma nota como a tela a vê. Datas em milissegundos desde a época (UTC). */
data class Nota(
    val id: String,
    val conteudo: String,
    val fixada: Boolean,
    val criadaEm: Long,
    val atualizadaEm: Long,
)

/** Espaço de notas que só existe neste aparelho (sem servidor). */
const val ESPACO_APARELHO = "aparelho"
