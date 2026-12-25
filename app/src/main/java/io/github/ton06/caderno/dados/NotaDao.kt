package io.github.ton06.caderno.dados

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import io.github.ton06.caderno.dominio.textoDaCopia
import kotlinx.coroutines.flow.Flow

@Dao
abstract class NotaDao {
    @Query("SELECT * FROM notas WHERE espaco = :espaco AND excluida = 0")
    abstract fun visiveis(espaco: String): Flow<List<NotaEntidade>>

    @Query("SELECT * FROM notas WHERE espaco = :espaco")
    abstract suspend fun todas(espaco: String): List<NotaEntidade>

    @Query("SELECT * FROM notas WHERE espaco = :espaco AND id = :id")
    abstract suspend fun buscar(espaco: String, id: String): NotaEntidade?

    @Upsert
    abstract suspend fun gravar(nota: NotaEntidade)

    @Query("DELETE FROM notas WHERE espaco = :espaco AND id = :id")
    abstract suspend fun apagar(espaco: String, id: String)

    /** Só limpa `pendente` se a nota não mudou desde o envio (`atualizadaEm` igual). */
    @Query(
        "UPDATE notas SET versaoRemota = :versao, pendente = 0 " +
            "WHERE espaco = :espaco AND id = :id AND atualizadaEm = :atualizadaEm",
    )
    abstract suspend fun marcarEnviada(espaco: String, id: String, versao: String, atualizadaEm: Long)

    @Query("SELECT COUNT(*) FROM notas WHERE espaco = :espaco AND pendente = 1")
    abstract fun pendentes(espaco: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM notas WHERE espaco = :espaco AND excluida = 0")
    abstract suspend fun contar(espaco: String): Int

    @Query("SELECT * FROM rascunhos WHERE espaco = :espaco")
    abstract suspend fun buscarRascunho(espaco: String): RascunhoEntidade?

    @Upsert
    abstract suspend fun gravarRascunho(rascunho: RascunhoEntidade)

    @Query("DELETE FROM rascunhos WHERE espaco = :espaco")
    abstract suspend fun apagarRascunho(espaco: String)

    /** Guardar grava a nota e apaga o rascunho do espaço como uma operação só (R5). */
    @Transaction
    open suspend fun gravarSemRascunho(nota: NotaEntidade) {
        gravar(nota)
        apagarRascunho(nota.espaco)
    }

    /**
     * Edita a nota e apaga o rascunho do espaço na mesma transação. Devolve
     * `null` se a linha mudou desde [esperado] ou foi excluída. Com [base],
     * compara a versão em que a edição começou: se a nota andou em outro lugar,
     * a versão atual vira cópia com a tag de conflito (R10).
     */
    @Transaction
    open suspend fun editarSemRascunho(
        espaco: String,
        id: String,
        texto: String,
        base: String?,
        esperado: Long,
        idDaCopia: String,
        agora: Long,
        pendente: Boolean,
    ): Edicao? {
        val atual = buscar(espaco, id)
        if (atual == null || atual.excluida || atual.atualizadaEm != esperado) return null
        val geraCopia = base != null && atual.conteudo != base && atual.conteudo != texto
        if (geraCopia) {
            gravar(
                NotaEntidade(
                    espaco = espaco, id = idDaCopia, conteudo = textoDaCopia(atual.conteudo),
                    fixada = atual.fixada, criadaEm = atual.criadaEm, atualizadaEm = agora,
                    pendente = pendente, excluida = false, versaoRemota = null,
                ),
            )
        }
        gravar(atual.copy(conteudo = texto, atualizadaEm = agora, pendente = pendente))
        apagarRascunho(espaco)
        return if (geraCopia) Edicao.COM_COPIA else Edicao.ATUALIZADA
    }

    /**
     * Grava `nova` só se a linha local continua como foi lida (`esperado` é o
     * `atualizadaEm` lido, ou `null` para "não existia"). Assim uma edição feita
     * durante a sincronização nunca é sobrescrita (princípio 1).
     */
    @Transaction
    open suspend fun gravarSeIgual(nova: NotaEntidade, esperado: Long?): Boolean {
        val atual = buscar(nova.espaco, nova.id)
        if (atual?.atualizadaEm != esperado) return false
        gravar(nova)
        return true
    }

    @Transaction
    open suspend fun apagarSeIgual(espaco: String, id: String, esperado: Long): Boolean {
        if (buscar(espaco, id)?.atualizadaEm != esperado) return false
        apagar(espaco, id)
        return true
    }

    /** Move as notas visíveis de um espaço para outro, como novas e pendentes. */
    @Transaction
    open suspend fun mover(origem: String, destino: String): Int {
        val notas = todas(origem).filterNot { it.excluida }
        for (n in notas) {
            gravar(n.copy(espaco = destino, pendente = true, versaoRemota = null))
            apagar(origem, n.id)
        }
        return notas.size
    }
}
