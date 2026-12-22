package io.github.ton06.caderno.dados

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NotaEntidade::class], version = 1, exportSchema = true)
abstract class BancoCaderno : RoomDatabase() {
    abstract fun notas(): NotaDao

    companion object {
        fun abrir(context: Context): BancoCaderno =
            Room.databaseBuilder(context, BancoCaderno::class.java, "caderno.db").build()
    }
}
