package io.github.ton06.caderno.dados

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.github.ton06.caderno.dominio.Nota

/** Texto em edição ainda não guardado; no máximo um por espaço. */
@Entity(tableName = "rascunhos")
data class RascunhoEntidade(
    @PrimaryKey val espaco: String,
    val notaId: String?,
    val base: String?,
    val texto: String,
)

data class Rascunho(val texto: String, val editando: Nota?, val originalExcluida: Boolean = false)

enum class Edicao { ATUALIZADA, COM_COPIA, NOTA_NOVA }
