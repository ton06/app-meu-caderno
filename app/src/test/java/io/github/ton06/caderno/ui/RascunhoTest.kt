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

    private fun abrirVm(espacoAtivo: MutableStateFlow<String> = espaco): NotasViewModel {
        val vm = NotasViewModel(repo, espacoAtivo)
        escopo.launch { vm.mensagens.collect { mensagens += it } }
        esperar("restauração inicial") { !vm.editor.value.restaurando }
        return vm
    }

    private fun criar(texto: String): Nota = runBlocking { repo.criar(ESPACO_APARELHO, texto)!! }

    private fun rascunho(espaco: String = ESPACO_APARELHO) = runBlocking { repo.rascunho(espaco) }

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
            esperar("restauração e descarte") {
                main.scheduler.runCurrent()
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
}
