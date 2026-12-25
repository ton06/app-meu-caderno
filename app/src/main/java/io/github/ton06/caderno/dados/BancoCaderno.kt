package io.github.ton06.caderno.dados

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [NotaEntidade::class, RascunhoEntidade::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class BancoCaderno : RoomDatabase() {
    abstract fun notas(): NotaDao

    companion object {
        fun abrir(context: Context): BancoCaderno =
            Room.databaseBuilder(context, BancoCaderno::class.java, "caderno.db").build()
    }
}
