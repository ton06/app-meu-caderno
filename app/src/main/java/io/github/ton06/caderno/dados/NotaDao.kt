package io.github.ton06.caderno.dados

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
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
