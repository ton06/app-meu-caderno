package io.github.ton06.caderno.ui

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.Rascunho
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Nota
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class RascunhoTest {
    private val d = UnconfinedTestDispatcher()
    private lateinit var banco: BancoCaderno
    private lateinit var repo: RepositorioDeNotas
    private val espaco = MutableStateFlow(ESPACO_APARELHO)
    private val mensagens = mutableListOf<String>()
    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private var agora = 1_000L
    private var proximoId = 0

    @Before
    fun abrir() {
        Dispatchers.setMain(d)
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioDeNotas(banco.notas(), relogio = { agora++ }, novoId = { "id${++proximoId}" })
    }

    @After
    fun fechar() {
        escopo.cancel()
        banco.close()
        Dispatchers.resetMain()
    }

    private fun esperar(motivo: String = "condição", condicao: () -> Boolean) {
        val limite = System.currentTimeMillis() + 3_000
        while (!condicao()) {
            if (System.currentTimeMillis() > limite) throw AssertionError("tempo esgotado: $motivo")
            Thread.sleep(10)
        }
    }

    private fun esperar(main: TestCoroutineScheduler, motivo: String, condicao: () -> Boolean) {
        val limite = System.currentTimeMillis() + 3_000
        while (true) {
            main.runCurrent()
            if (condicao()) return
            if (System.currentTimeMillis() > limite) throw AssertionError("tempo esgotado: $motivo")
            Thread.sleep(10)
        }
    }

    private fun coletar(vm: NotasViewModel) { escopo.launch { vm.mensagens.collect { mensagens += it } } }

    private fun abrirVm(espacoAtivo: MutableStateFlow<String> = espaco): NotasViewModel {
        val vm = NotasViewModel(repo, espacoAtivo)
        coletar(vm)
        esperar("restauração inicial") { !vm.editor.value.restaurando }
        return vm
    }

    private fun criar(texto: String): Nota = runBlocking { repo.criar(ESPACO_APARELHO, texto)!! }

    private fun rascunho(espaco: String = ESPACO_APARELHO) = runBlocking { repo.rascunho(espaco) }

    private fun notas(espaco: String) = runBlocking { repo.notas(espaco).first() }

    @Test
    fun notaNovaVoltaComTextoIdenticoCursorNoFimEBarraRecolhida() {
        val vm = abrirVm()
        vm.abrirEditor()
        vm.digitar(TextFieldValue("ideia"))
        runBlocking { vm.preservarAgora() }

        assertEquals("ideia", rascunho()?.texto)

        val reaberto = abrirVm()
        val editor = reaberto.editor.value
        assertTrue(editor.aberto)
        assertNull(editor.editando)
        assertEquals("ideia", editor.texto.text)
        assertEquals(TextRange(5), editor.texto.selection)
        assertEquals(false, editor.barraAberta)
    }

    @Test
    fun notaExistenteVoltaLigadaAMesmaNotaSemMudarALista() {
        val nota = criar("a")
        val vm = abrirVm()
        vm.abrirEditor(nota)
        esperar("editor abrir") { vm.editor.value.aberto }
        vm.digitar(TextFieldValue("a b"))
        runBlocking { vm.preservarAgora() }

        val lista = runBlocking { repo.notas(ESPACO_APARELHO).first() }
        assertEquals(listOf("a"), lista.map { it.conteudo })

        val reaberto = abrirVm()
        val editor = reaberto.editor.value
        assertTrue(editor.aberto)
        assertEquals(nota.id, editor.editando?.id)
        assertEquals("a", editor.editando?.conteudo)
        assertEquals("a b", editor.texto.text)
        assertEquals(TextRange(3), editor.texto.selection)
        assertEquals(false, editor.barraAberta)
    }

    @Test
    fun gravaSozinhoEmAteUmSegundoSemSairDoApp() {
        val vm = abrirVm()
        vm.abrirEditor()
        vm.digitar(TextFieldValue("digitado"))
        assertNull(rascunho())

        d.scheduler.advanceTimeBy(1_000)
        d.scheduler.runCurrent()
        esperar("gravação em até 1 s") { rascunho()?.texto == "digitado" }

        val reaberto = abrirVm()
        assertEquals("digitado", reaberto.editor.value.texto.text)
    }

    @Test
    fun abrirEditorDuranteRestauracaoPedeDescarteEEncerraRascunho() {
        runBlocking { repo.preservar(ESPACO_APARELHO, Rascunho("x", null)) }
        val main = StandardTestDispatcher()
        Dispatchers.setMain(main)
        try {
            val vm = NotasViewModel(repo, espaco)
            assertTrue(vm.editor.value.restaurando)
            vm.abrirEditor()
            esperar(main.scheduler, "restauração e descarte") {
                !vm.editor.value.restaurando && vm.editor.value.troca != null
            }

            assertNotNull(vm.editor.value.troca)
            assertEquals("x", vm.editor.value.texto.text)
            assertEquals("x", rascunho()?.texto)

            vm.continuarEscrevendo()
            assertNull(vm.editor.value.troca)
            assertTrue(vm.editor.value.aberto)
            assertEquals("x", vm.editor.value.texto.text)
        } finally {
            Dispatchers.setMain(d)
        }
    }

    @Test
    fun editorSemMudancaNaoGeraRascunho() {
        val nota = criar("a")
        val vm = abrirVm()
        vm.abrirEditor(nota)
        esperar("editor abrir") { vm.editor.value.aberto }
        runBlocking { vm.preservarAgora() }
        assertNull(rascunho())

        val reaberto = abrirVm()
        assertEquals(false, reaberto.editor.value.aberto)
    }

    @Test
    fun guardarEReabrirDeixaUmaNotaSo() {
        val vm = abrirVm()
        vm.abrirEditor()
        vm.digitar(TextFieldValue("ideia"))
        runBlocking { vm.preservarAgora() }

        val restaurado = abrirVm()
        restaurado.guardar()
        esperar("guardar") { !restaurado.editor.value.aberto }

        val notas = runBlocking { repo.notas(ESPACO_APARELHO).first() }
        assertEquals(listOf("ideia"), notas.map { it.conteudo })
        assertNull(rascunho())

        val reaberto = abrirVm()
        assertEquals(false, reaberto.editor.value.aberto)
    }

    @Test
    fun preservarAntesDaTransacaoDeGuardarGravaRascunhoEDepoisNaoRecria() {
        runBlocking { repo.preservar(ESPACO_APARELHO, Rascunho("ideia", null)) }
        val main = StandardTestDispatcher()
        Dispatchers.setMain(main)
        try {
            val vm = NotasViewModel(repo, espaco)
            coletar(vm)
            esperar(main.scheduler, "restauração") { !vm.editor.value.restaurando }

            vm.guardar()
            runBlocking { vm.preservarAgora() }
            assertEquals("ideia", rascunho()?.texto)

            esperar(main.scheduler, "guardar") {
                runBlocking { repo.notas(ESPACO_APARELHO).first() }.isNotEmpty() && !vm.editor.value.aberto
            }
            assertNull(rascunho())

            runBlocking { vm.preservarAgora() }
            assertNull(rascunho())
        } finally {
            Dispatchers.setMain(d)
        }
    }

    @Test
    fun preservarDepoisDeGuardarFalharGravaRascunho() {
        val vm = abrirVm()
        vm.abrirEditor()
        vm.digitar(TextFieldValue("ideia"))
        banco.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER recusa_notas BEFORE INSERT ON notas BEGIN SELECT RAISE(ABORT, 'recusa'); END",
        )
        vm.guardar()
        esperar("falha de guardar") { !vm.editor.value.guardando }

        assertTrue(vm.editor.value.aberto)
        assertNull(rascunho())
        runBlocking { vm.preservarAgora() }
        assertEquals("ideia", rascunho()?.texto)
    }

    @Test
    fun cancelarApagaORascunho() {
        val vm = abrirVm()
        vm.abrirEditor()
        vm.digitar(TextFieldValue("ideia"))
        runBlocking { vm.preservarAgora() }
        assertEquals("ideia", rascunho()?.texto)

        vm.fecharEditor()
        esperar("rascunho apagado") { rascunho() == null }
        val reaberto = abrirVm()
        assertEquals(false, reaberto.editor.value.aberto)
    }

    @Test
    fun descartarETrocarApagaORascunho() {
        val nota = criar("b")
        runBlocking { repo.preservar(ESPACO_APARELHO, Rascunho("x", null)) }
        val vm = abrirVm()
        vm.abrirEditor(nota)
        assertEquals(nota.id, vm.editor.value.troca?.nota?.id)

        vm.descartarETrocar()
        esperar("editor com a outra nota") { vm.editor.value.texto.text == "b" }
        esperar("rascunho apagado") { rascunho() == null }
        val reaberto = abrirVm()
        assertEquals(false, reaberto.editor.value.aberto)
    }

    @Test
    fun excluirNotaEmEdicaoApagaORascunho() {
        val nota = criar("a")
        runBlocking { repo.preservar(ESPACO_APARELHO, Rascunho("a b", nota)) }
        val vm = abrirVm()
        assertTrue(vm.editor.value.aberto)

        vm.excluir(nota)
        esperar("editor fechado") { !vm.editor.value.aberto }
        esperar("rascunho apagado") { rascunho() == null }
        val reaberto = abrirVm()
        assertEquals(false, reaberto.editor.value.aberto)
    }

    @Test
    fun avisaAoRestaurarQuandoANotaOriginalFoiExcluida() {
        val nota = criar("a")
        runBlocking { repo.preservar(ESPACO_APARELHO, Rascunho("a b", nota)) }
        runBlocking { banco.notas().apagar(ESPACO_APARELHO, nota.id) }

        val vm = abrirVm()
        val editor = vm.editor.value
        assertTrue(editor.aberto)
        assertNull(editor.editando)
        assertEquals("a b", editor.texto.text)
        esperar("aviso de nota excluída") {
            mensagens.contains("A nota original foi excluída; o texto voltou como nota nova.")
        }
    }

    @Test
    fun avisaAoGuardarQuandoANotaOriginalFoiExcluida() {
        val nota = criar("a")
        val vm = abrirVm()
        vm.abrirEditor(nota)
        esperar("editor abrir") { vm.editor.value.aberto }
        vm.digitar(TextFieldValue("a b"))
        runBlocking { banco.notas().apagar(ESPACO_APARELHO, nota.id) }

        vm.guardar()
        esperar("guardar") { !vm.editor.value.aberto }
        assertEquals(listOf("a b"), runBlocking { repo.notas(ESPACO_APARELHO).first() }.map { it.conteudo })
        esperar("aviso de nota excluída") {
            mensagens.contains("A nota original foi excluída; o texto virou uma nota nova.")
        }
        assertNull(rascunho())
    }

    @Test
    fun avisaECriaCopiaQuandoANotaMudouEnquantoEditava() {
        val nota = criar("a")
        runBlocking { repo.preservar(ESPACO_APARELHO, Rascunho("a b", nota)) }
        runBlocking {
            banco.notas().gravar(banco.notas().buscar(ESPACO_APARELHO, nota.id)!!.copy(conteudo = "a c"))
        }

        val vm = abrirVm()
        vm.guardar()
        esperar("guardar") { !vm.editor.value.aberto }
        val notas = runBlocking { repo.notas(ESPACO_APARELHO).first() }
        assertEquals(2, notas.size)
        assertEquals("a b", notas.single { it.id == nota.id }.conteudo)
        assertEquals("a c\n\n#cópia-em-conflito", notas.single { it.id != nota.id }.conteudo)
        esperar("aviso de cópia") {
            mensagens.contains("Nota atualizada. A outra versão virou uma cópia com #cópia-em-conflito.")
        }
        assertNull(rascunho())
    }

    @Test
    fun trocarDeEspacoPreservaAvisaEFechaEVoltarRestaura() {
        val vm = abrirVm()
        vm.abrirEditor()
        vm.digitar(TextFieldValue("x"))

        espaco.value = "servidor:x"
        esperar("troca para servidor") {
            vm.editor.value.espaco == "servidor:x" && !vm.editor.value.restaurando
        }
        assertEquals(false, vm.editor.value.aberto)
        assertEquals("x", rascunho(ESPACO_APARELHO)?.texto)
        assertNull(rascunho("servidor:x"))
        esperar("aviso de troca") {
            mensagens.contains("O texto não guardado ficou como rascunho no espaço anterior.")
        }

        espaco.value = ESPACO_APARELHO
        esperar("volta para o aparelho") {
            vm.editor.value.espaco == ESPACO_APARELHO && !vm.editor.value.restaurando
        }
        assertTrue(vm.editor.value.aberto)
        assertEquals("x", vm.editor.value.texto.text)
    }

    @Test
    fun guardarEmCadaEspacoGravaSoNoSeu() {
        val vm = abrirVm()
        vm.abrirEditor()
        vm.digitar(TextFieldValue("texto do aparelho"))

        espaco.value = "servidor:x"
        esperar("troca para servidor") { vm.editor.value.espaco == "servidor:x" && !vm.editor.value.restaurando }
        vm.abrirEditor()
        vm.digitar(TextFieldValue("texto do servidor"))

        espaco.value = ESPACO_APARELHO
        esperar("rascunho do aparelho") {
            vm.editor.value.espaco == ESPACO_APARELHO && !vm.editor.value.restaurando &&
                vm.editor.value.texto.text == "texto do aparelho"
        }
        vm.guardar()
        esperar("guardar aparelho") { !vm.editor.value.aberto }

        espaco.value = "servidor:x"
        esperar("rascunho do servidor") {
            vm.editor.value.espaco == "servidor:x" && !vm.editor.value.restaurando &&
                vm.editor.value.texto.text == "texto do servidor"
        }
        vm.guardar()
        esperar("guardar servidor") { !vm.editor.value.aberto }

        assertEquals(listOf("texto do aparelho"), notas(ESPACO_APARELHO).map { it.conteudo })
        assertEquals(listOf("texto do servidor"), notas("servidor:x").map { it.conteudo })
        assertNull(rascunho(ESPACO_APARELHO))
        assertNull(rascunho("servidor:x"))
    }

    @Test
    fun trocarDuranteGuardarNaoFechaOEditorDoEspacoNovo() {
        val entrou = CountDownLatch(1)
        val liberado = CountDownLatch(1)
        val bloquear = AtomicBoolean(false)
        repo = RepositorioDeNotas(
            banco.notas(),
            relogio = {
                if (bloquear.get()) {
                    entrou.countDown()
                    liberado.await(3, TimeUnit.SECONDS)
                }
                agora++
            },
            novoId = { "id${++proximoId}" },
        )
        runBlocking { repo.preservar("servidor:x", Rascunho("rascunho do servidor", null)) }
        val vm = abrirVm()
        vm.abrirEditor()
        vm.digitar(TextFieldValue("texto do aparelho"))
        bloquear.set(true)

        vm.guardar()
        assertTrue(entrou.await(1, TimeUnit.SECONDS))
        espaco.value = "servidor:x"
        Thread.sleep(50)
        liberado.countDown()

        esperar("editor do servidor aberto") {
            vm.editor.value.espaco == "servidor:x" && !vm.editor.value.restaurando &&
                vm.editor.value.aberto && vm.editor.value.texto.text == "rascunho do servidor"
        }
        assertEquals(listOf("texto do aparelho"), notas(ESPACO_APARELHO).map { it.conteudo })
        assertEquals("rascunho do servidor", rascunho("servidor:x")?.texto)
    }

    @Test
    fun moverNotasDoAparelhoNaoLevaORascunho() {
        val nota = criar("a")
        runBlocking { repo.preservar(ESPACO_APARELHO, Rascunho("a b", nota)) }
        runBlocking { repo.moverDoAparelho("servidor:x") }

        assertEquals(listOf("a"), notas("servidor:x").map { it.conteudo })
        assertNull(rascunho("servidor:x"))
        assertEquals("a b", rascunho(ESPACO_APARELHO)?.texto)

        val vm = abrirVm()
        assertTrue(vm.editor.value.aberto)
        assertNull(vm.editor.value.editando)
        assertEquals("a b", vm.editor.value.texto.text)
        esperar("aviso de nota excluída") {
            mensagens.contains("A nota original foi excluída; o texto voltou como nota nova.")
        }
    }

    @Test
    fun falhaAoGravarRascunhoMantemTextoEAvisaUmaVezAteVoltarAGravar() {
        val aviso = "Não foi possível preservar o rascunho neste aparelho."
        val vm = abrirVm()
        vm.abrirEditor()
        banco.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER recusa_rascunho BEFORE INSERT ON rascunhos BEGIN SELECT RAISE(ABORT, 'recusa'); END",
        )

        vm.digitar(TextFieldValue("primeira"))
        runBlocking { vm.preservarAgora() }
        assertEquals("primeira", vm.editor.value.texto.text)
        assertTrue(vm.editor.value.aberto)
        esperar("aviso de falha") { mensagens.count { it == aviso } == 1 }
        assertNull(rascunho())

        vm.digitar(TextFieldValue("segunda"))
        runBlocking { vm.preservarAgora() }
        assertEquals(1, mensagens.count { it == aviso })
        assertNull(rascunho())

        banco.openHelper.writableDatabase.execSQL("DROP TRIGGER recusa_rascunho")
        vm.digitar(TextFieldValue("terceira"))
        runBlocking { vm.preservarAgora() }
        assertEquals("terceira", rascunho()?.texto)
        assertEquals("terceira", vm.editor.value.texto.text)
        assertEquals(1, mensagens.count { it == aviso })
    }
}
