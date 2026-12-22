package io.github.ton06.caderno.dados

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {
    @Query("SELECT * FROM notas WHERE espaco = :espaco AND excluida = 0")
    fun visiveis(espaco: String): Flow<List<NotaEntidade>>

    @Query("SELECT * FROM notas WHERE espaco = :espaco")
    suspend fun todas(espaco: String): List<NotaEntidade>

    @Query("SELECT * FROM notas WHERE espaco = :espaco AND id = :id")
    suspend fun buscar(espaco: String, id: String): NotaEntidade?

    @Upsert
    suspend fun gravar(nota: NotaEntidade)

    @Query("DELETE FROM notas WHERE espaco = :espaco AND id = :id")
    suspend fun apagar(espaco: String, id: String)

    /** Só limpa `pendente` se a nota não mudou desde o envio (`atualizadaEm` igual). */
    @Query(
        "UPDATE notas SET versaoRemota = :versao, pendente = 0 " +
            "WHERE espaco = :espaco AND id = :id AND atualizadaEm = :atualizadaEm",
    )
    suspend fun marcarEnviada(espaco: String, id: String, versao: String, atualizadaEm: Long)

    @Query("SELECT COUNT(*) FROM notas WHERE espaco = :espaco AND pendente = 1")
    fun pendentes(espaco: String): Flow<Int>
}
