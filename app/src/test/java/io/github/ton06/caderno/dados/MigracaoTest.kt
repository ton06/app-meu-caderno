package io.github.ton06.caderno.dados

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** R14/A19: banco da versão anterior abre na 2 sem perder notas nem criar rascunho. */
@RunWith(RobolectricTestRunner::class)
class MigracaoTest {
    private val contexto = ApplicationProvider.getApplicationContext<Context>()
    private val nome = "migracao-teste.db"
    private var banco: BancoCaderno? = null

    @Before
    fun preparar() {
        contexto.deleteDatabase(nome)
        val db = contexto.openOrCreateDatabase(nome, Context.MODE_PRIVATE, null)
        // SQL do esquema 1 versionado em app/schemas/.../1.json.
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `notas` (`espaco` TEXT NOT NULL, `id` TEXT NOT NULL, " +
                "`conteudo` TEXT NOT NULL, `fixada` INTEGER NOT NULL, `criadaEm` INTEGER NOT NULL, " +
                "`atualizadaEm` INTEGER NOT NULL, `pendente` INTEGER NOT NULL, `excluida` INTEGER NOT NULL, " +
                "`versaoRemota` TEXT, PRIMARY KEY(`espaco`, `id`))",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_notas_espaco_excluida` ON `notas` (`espaco`, `excluida`)",
        )
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        db.execSQL(
            "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '25ac12167e8e06001a1b840a51563a67')",
        )
        db.execSQL(
            "INSERT INTO notas (espaco, id, conteudo, fixada, criadaEm, atualizadaEm, pendente, excluida, versaoRemota) " +
                "VALUES ('$ESPACO_APARELHO', 'n1', 'guardada antes de atualizar', 1, 100, 200, 0, 0, NULL)",
        )
        db.version = 1
        db.close()
    }

    @After
    fun limpar() {
        banco?.close()
        contexto.deleteDatabase(nome)
    }

    @Test
    fun abreNaVersao2ComAsNotasIguaisESemRascunho() = runTest {
        banco = Room.databaseBuilder(contexto, BancoCaderno::class.java, nome)
            .allowMainThreadQueries().build()
        val aberto = banco!!

        assertEquals(2, aberto.openHelper.readableDatabase.version)

        val notas = aberto.notas().visiveis(ESPACO_APARELHO).first()
        assertEquals(1, notas.size)
        val nota = notas.single()
        assertEquals("n1", nota.id)
        assertEquals("guardada antes de atualizar", nota.conteudo)
        assertEquals(100L, nota.criadaEm)
        assertEquals(200L, nota.atualizadaEm)
        assertEquals(true, nota.fixada)

        val db = aberto.openHelper.readableDatabase
        db.query("SELECT COUNT(*) FROM rascunhos").use { c ->
            c.moveToFirst()
            assertEquals(0, c.getInt(0))
        }
    }
}
