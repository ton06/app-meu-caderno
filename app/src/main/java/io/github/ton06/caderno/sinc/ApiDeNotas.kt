package io.github.ton06.caderno.sinc

/** Nota como o servidor a vê. Datas em milissegundos. */
data class NotaRemota(
    val id: String,
    val conteudo: String,
    val fixada: Boolean,
    val criadaEm: Long,
    val atualizadaEm: Long,
    val arquivada: Boolean = false,
)

/** O que o motor de sincronização precisa do servidor. As chamadas bloqueiam. */
interface ApiDeNotas {
    /** Notas normais (não arquivadas) de primeiro nível, todas as páginas. */
    fun listar(): List<NotaRemota>

    /** `null` se a nota não existe (excluída). */
    fun obter(id: String): NotaRemota?

    /** Cria com o id do aparelho; lança [io.github.ton06.caderno.rede.ErroDoServidor.JaExiste] se o id já existe. */
    fun criar(id: String, conteudo: String, fixada: Boolean, criadaEm: Long): NotaRemota

    fun atualizar(id: String, conteudo: String, fixada: Boolean): NotaRemota

    /** Não falha se a nota já não existe. */
    fun excluir(id: String)
}
