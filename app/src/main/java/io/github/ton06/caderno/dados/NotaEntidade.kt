package io.github.ton06.caderno.dados

import androidx.room.Entity
import androidx.room.Index
import io.github.ton06.caderno.dominio.Nota

/**
 * Nota no banco. O par (espaço, id) é único; o id é o mesmo `memoId` usado no
 * servidor. `pendente` marca alteração ainda não enviada; `excluida` guarda a
 * exclusão até o servidor confirmar; `versaoRemota` é o `updateTime` do
 * servidor na última sincronização (nulo se nunca foi enviada).
 */
@Entity(tableName = "notas", primaryKeys = ["espaco", "id"], indices = [Index("espaco", "excluida")])
data class NotaEntidade(
    val espaco: String,
    val id: String,
    val conteudo: String,
    val fixada: Boolean,
    val criadaEm: Long,
    val atualizadaEm: Long,
    val pendente: Boolean,
    val excluida: Boolean,
    val versaoRemota: String?,
) {
    fun paraNota() = Nota(id, conteudo, fixada, criadaEm, atualizadaEm)
}
