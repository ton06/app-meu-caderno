package io.github.ton06.caderno.sinc

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.TAG_DE_CONFLITO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random

/** C1: 100 alterações offline nas duas pontas, depois sincronizar; nada se perde. */
@RunWith(RobolectricTestRunner::class)
class AleatorioTest {
    private val espaco = "servidor:aleatorio"

    private class Rastro {
        var mudouLocal = false
        var mudouRemoto = false
        var excluidaLocal = false
        var excluidaRemota = false
    }

    @Test
    fun cemAlteracoesSemPerda() = runTest {
        for (semente in 1..20) rodada(semente)
    }

    private suspend fun rodada(semente: Int) {
        val banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        var ids = 0
        var agora = 10_000_000L
        val repo = RepositorioDeNotas(banco.notas(), relogio = { agora += 1_000; agora }, novoId = { "n${++ids}" })
        val memos = MemosFalso()
        val sinc = Sincronizador(banco.notas(), memos, novoId = { "c${++ids}" })
        val sorte = Random(semente)

        repeat(10) { repo.criar(espaco, "base $it") }
        repeat(5) { memos.webCriar("w$it", "web base $it") }
        sinc.sincronizar(espaco)

        val rastros = mutableMapOf<String, Rastro>()
        val diario = mutableListOf<String>()
        var texto = 0
        repeat(100) {
            val locais = repo.notas(espaco).first()
            val remotas = memos.notas.values.toList()
            val op = sorte.nextInt(8)
            diario += "op$op"
            when (op) {
                0 -> repo.criar(espaco, "nova local ${texto++}")!!.let { rastros[it.id] = Rastro().apply { mudouLocal = true } }
                1, 2 -> locais.randomOrNull(sorte)?.let {
                    diario += "editou local ${it.id} ${it.conteudo}"
                    repo.editar(espaco, it.id, "local ${texto++}")
                    rastros.getOrPut(it.id) { Rastro() }.mudouLocal = true
                }
                3 -> locais.randomOrNull(sorte)?.let {
                    repo.fixar(espaco, it.id, !it.fixada)
                    diario += "fixou local ${it.id} ${it.conteudo}"
                    rastros.getOrPut(it.id) { Rastro() }.mudouLocal = true
                }
                4 -> locais.randomOrNull(sorte)?.let {
                    repo.excluir(espaco, it.id)
                    diario += "excluiu local ${it.id} ${it.conteudo}"
                    rastros.getOrPut(it.id) { Rastro() }.excluidaLocal = true
                }
                5 -> "w${100 + texto}".let { id ->
                    memos.webCriar(id, "nova web ${texto++}")
                    rastros[id] = Rastro().apply { mudouRemoto = true }
                }
                6 -> remotas.randomOrNull(sorte)?.let {
                    diario += "editou web ${it.id} ${it.conteudo}"
                    memos.webEditar(it.id, "web ${texto++}")
                    rastros.getOrPut(it.id) { Rastro() }.mudouRemoto = true
                }
                else -> remotas.randomOrNull(sorte)?.let {
                    memos.webExcluir(it.id)
                    diario += "excluiu web ${it.id} ${it.conteudo}"
                    rastros.getOrPut(it.id) { Rastro() }.excluidaRemota = true
                }
            }
        }

        // O que precisa sobreviver: a última versão de cada ponta, se ela mudou ali
        // ou se a outra ponta não mexeu na nota. Sem mudança local, o texto local
        // é a versão antiga, superada pela edição ou exclusão do outro lado.
        val esperados = mutableSetOf<String>()
        for (n in repo.notas(espaco).first()) {
            val r = rastros[n.id]
            if (r == null || r.mudouLocal || (!r.mudouRemoto && !r.excluidaRemota)) esperados += n.conteudo
        }
        for (n in memos.notas.values) {
            val r = rastros[n.id]
            if (r == null || r.mudouRemoto || (!r.mudouLocal && !r.excluidaLocal)) esperados += n.conteudo
        }

        sinc.sincronizar(espaco)
        sinc.sincronizar(espaco)

        val finaisLocais = repo.notas(espaco).first().map { it.conteudo to it.fixada }.sortedBy { it.first }
        val finaisRemotos = memos.notas.values.map { it.conteudo to it.fixada }.sortedBy { it.first }
        assertEquals("semente $semente: pontas diferentes", finaisRemotos, finaisLocais)
        val textos = finaisLocais.map { it.first.removeSuffix("\n\n$TAG_DE_CONFLITO") }.toSet()
        for (e in esperados) assertTrue("semente $semente: perdeu \"$e\" " + diario, e in textos)
        assertEquals(0, banco.notas().pendentes(espaco).first())
        banco.close()
    }
}
