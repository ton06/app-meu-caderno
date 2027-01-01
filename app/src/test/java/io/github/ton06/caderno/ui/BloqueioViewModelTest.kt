package io.github.ton06.caderno.ui

import android.content.Context
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.PreferenciaDeBloqueio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
class BloqueioViewModelTest {
    private val prefs = PreferenciaDeBloqueio(
        ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("bloqueio-teste", Context.MODE_PRIVATE),
    )
    private var temTela = true
    private var relogio = 1_000L

    private fun novo() = BloqueioViewModel(prefs, { temTela }, relogio = { relogio })

    @Before
    fun limpar() {
        prefs.ligado = false
        prefs.desativacaoPorAvisar = false
    }

    @Test
    fun novaInstalacaoVemDesligadaEFazNada() {
        val vm = novo()
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = null), vm.estado.value)
    }

    @Test
    fun preferenciaDesligadaPorPadrao() {
        val nova = PreferenciaDeBloqueio(
            ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("bloqueio-instalacao-nova", Context.MODE_PRIVATE),
        )
        assertFalse(nova.ligado)
        assertFalse(nova.desativacaoPorAvisar)
    }

    // T02 — R1, R3, R4, R5, A2, A3, A4, A5

    @Test
    fun ligarSoMudaComRespostaPositiva() {
        val vm = novo()
        assertTrue(vm.pedir(Pedido.LIGAR))
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false), vm.estado.value)
        vm.responder(true)
        assertTrue(prefs.ligado)
        assertEquals(EstadoDoBloqueio(ligado = true, bloqueado = false), vm.estado.value)
    }

    @Test
    fun cancelarLigarMantemDesligado() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR)
        vm.responder(false)
        assertFalse(prefs.ligado)
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false), vm.estado.value)
    }

    @Test
    fun desligarSoMudaComRespostaPositiva() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR); vm.responder(true)
        assertTrue(vm.pedir(Pedido.DESLIGAR))
        assertTrue(prefs.ligado)
        vm.responder(true)
        assertFalse(prefs.ligado)
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false), vm.estado.value)
    }

    @Test
    fun cancelarDesligarMantemLigado() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR); vm.responder(true)
        vm.pedir(Pedido.DESLIGAR)
        vm.responder(false)
        assertTrue(prefs.ligado)
        assertEquals(EstadoDoBloqueio(ligado = true, bloqueado = false), vm.estado.value)
    }

    @Test
    fun respostaSemPedidoEIgnorada() {
        val vm = novo()
        vm.responder(true)
        assertFalse(prefs.ligado)
        vm.pedir(Pedido.LIGAR)
        vm.responder(true)
        vm.responder(true)
        assertTrue(prefs.ligado)
        vm.responder(false)
        assertTrue(prefs.ligado)
    }

    @Test
    fun umaConfirmacaoNaoServeDuasVezes() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR)
        vm.responder(true)
        // O pedido já foi consumido: a resposta seguinte não desliga nem liga nada.
        vm.responder(false)
        assertTrue(prefs.ligado)
        vm.responder(true)
        assertTrue(prefs.ligado)
        // E um pedido novo recebe a própria resposta, não a anterior.
        vm.pedir(Pedido.DESLIGAR)
        assertTrue(prefs.ligado)
        vm.responder(false)
        assertTrue(prefs.ligado)
    }

    @Test
    fun pedidoNovoSubstituiOAnterior() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR)
        vm.pedir(Pedido.DESLIGAR)
        vm.responder(true)
        assertFalse(prefs.ligado)
    }

    @Test
    fun semBloqueioDeTelaNaoLigaEAvisa() {
        temTela = false
        val vm = novo()
        assertFalse(vm.pedir(Pedido.LIGAR))
        assertEquals(AvisoDoBloqueio.SEM_BLOQUEIO_DE_TELA, vm.estado.value.aviso)
        assertFalse(prefs.ligado)
        // Responder sem pedido não liga.
        vm.responder(true)
        assertFalse(prefs.ligado)
    }

    @Test
    fun bloqueioDeTelaRemovidoDuranteAConfirmacaoNaoLiga() {
        val vm = novo()
        assertTrue(vm.pedir(Pedido.LIGAR))
        temTela = false
        vm.responder(true)
        assertFalse(prefs.ligado)
        assertEquals(AvisoDoBloqueio.SEM_BLOQUEIO_DE_TELA, vm.estado.value.aviso)
    }

    // T03 — R6, R7, R8, A6, A7, A8, A9, A10

    @Test
    fun aberturaNovaComecaBloqueadaQuandoLigado() {
        prefs.ligado = true
        val vm = novo()
        assertEquals(EstadoDoBloqueio(ligado = true, bloqueado = true), vm.estado.value)
        vm.responder(true) // resposta sem pedido não desbloqueia
        assertTrue(vm.estado.value.bloqueado)
    }

    @Test
    fun menosDeTrintaSegundosRetomaSemPedir() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR); vm.responder(true)
        vm.aoSair()
        relogio += 29_999
        vm.aoEntrar()
        assertEquals(EstadoDoBloqueio(ligado = true, bloqueado = false), vm.estado.value)
    }

    @Test
    fun trintaSegundosBloqueia() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR); vm.responder(true)
        vm.aoSair()
        relogio += 30_000
        vm.aoEntrar()
        assertEquals(EstadoDoBloqueio(ligado = true, bloqueado = true), vm.estado.value)
    }

    @Test
    fun relogioPadraoIgnoraADataDoSistemaEDormirConta() {
        prefs.ligado = true
        val vm = BloqueioViewModel(prefs, { temTela })
        assertTrue(vm.pedir(Pedido.DESBLOQUEAR))
        vm.responder(true)
        assertFalse(vm.estado.value.bloqueado)
        vm.aoSair()
        // A pessoa atrasa o relógio do aparelho em uma hora: não interfere no prazo monotônico.
        val antes = SystemClock.uptimeMillis()
        mudarDataDoSistema(-3_600_000)
        assertTrue(SystemClock.uptimeMillis() <= antes - 3_500_000)
        ShadowSystemClock.advanceBy(Duration.ofSeconds(29))
        vm.aoEntrar()
        assertFalse(vm.estado.value.bloqueado)
        vm.aoSair()
        // Dormir o aparelho também conta no prazo.
        ShadowSystemClock.simulateDeepSleep(Duration.ofSeconds(30))
        vm.aoEntrar()
        assertTrue(vm.estado.value.bloqueado)
    }

    /** Em Robolectric, mexer no uptime simula um ajuste do relógio do aparelho; o prazo usa `elapsedRealtime`. */
    private fun mudarDataDoSistema(deltaMs: Long) {
        val campo = Class.forName("org.robolectric.shadows.ShadowPausedSystemClock")
            .getDeclaredField("currentUptimeNs").apply { isAccessible = true }
        campo.setLong(null, campo.getLong(null) + deltaMs * 1_000_000)
    }

    @Test
    fun desligarDemoradoBemSucedidoDesligaEAbre() {
        prefs.ligado = true
        val vm = novo()
        assertTrue(vm.pedir(Pedido.DESBLOQUEAR)); vm.responder(true)
        assertTrue(vm.pedir(Pedido.DESLIGAR))
        vm.aoSair()
        relogio += 60_000
        vm.aoEntrar()
        assertTrue(vm.estado.value.bloqueado)
        assertFalse(vm.podeOferecer()) // o pedido de desligar ainda vai responder
        vm.responder(true)
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false), vm.estado.value)
        assertFalse(prefs.ligado)
    }

    @Test
    fun confirmacaoDemoradaDeDesbloqueioDeixaAberto() {
        prefs.ligado = true
        val vm = novo()
        assertTrue(vm.pedir(Pedido.DESBLOQUEAR))
        vm.aoSair()
        relogio += 60_000
        vm.aoEntrar() // ainda bloqueado e pedindo de novo
        assertTrue(vm.estado.value.bloqueado)
        // A resposta do pedido antigo chegou depois do onStart: é a última a valer.
        vm.responder(true)
        assertEquals(EstadoDoBloqueio(ligado = true, bloqueado = false), vm.estado.value)
    }

    @Test
    fun ligarComAppForaEDemorarNaoBloqueiaNaVolta() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR)
        vm.aoSair()
        relogio += 60_000
        vm.responder(true)
        vm.aoEntrar()
        assertEquals(EstadoDoBloqueio(ligado = true, bloqueado = false), vm.estado.value)
    }

    // T04 — R10, R11, A14

    @Test
    fun ofereceConfirmacaoUmaVezPorBloqueio() {
        prefs.ligado = true
        val vm = novo()
        assertTrue(vm.podeOferecer())
        assertFalse(vm.podeOferecer())
    }

    @Test
    fun cancelarVariasVezesMantemBloqueadoEAceitaNovoPedido() {
        prefs.ligado = true
        val vm = novo()
        repeat(3) {
            assertTrue(vm.pedir(Pedido.DESBLOQUEAR))
            vm.responder(false)
            assertTrue(vm.estado.value.bloqueado)
        }
        assertTrue(vm.pedir(Pedido.DESBLOQUEAR))
        vm.responder(true)
        assertFalse(vm.estado.value.bloqueado)
    }

    @Test
    fun novoBloqueioOfereceDeNovo() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR); vm.responder(true)
        assertFalse(vm.podeOferecer())
        vm.aoSair()
        relogio += 30_000
        vm.aoEntrar()
        assertTrue(vm.estado.value.bloqueado)
        assertTrue(vm.podeOferecer())
    }

    // T05 — R15, R16, A19, A20, A21

    @Test
    fun semDigitalContinuaBloqueando() {
        prefs.ligado = true
        val vm = novo()
        vm.aoEntrar()
        assertTrue(vm.estado.value.bloqueado)
        assertNull(vm.estado.value.aviso)
        assertTrue(vm.pedir(Pedido.DESBLOQUEAR))
        vm.responder(true)
        assertFalse(vm.estado.value.bloqueado)
    }

    @Test
    fun semBloqueioDeTelaAoAbrirDesligaEAvisa() {
        prefs.ligado = true
        temTela = false
        val vm = novo()
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = AvisoDoBloqueio.DESATIVADO), vm.estado.value)
        assertFalse(prefs.ligado)
        assertTrue(prefs.desativacaoPorAvisar)
    }

    @Test
    fun semBloqueioDeTelaNaVoltaDesligaEAvisa() {
        val vm = novo()
        vm.pedir(Pedido.LIGAR); vm.responder(true)
        vm.aoSair()
        temTela = false
        relogio += 30_000
        vm.aoEntrar()
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = AvisoDoBloqueio.DESATIVADO), vm.estado.value)
        assertFalse(prefs.ligado)
    }

    @Test
    fun semBloqueioDeTelaAoDesbloquearDesligaEAvisa() {
        prefs.ligado = true
        val vm = novo()
        assertTrue(vm.pedir(Pedido.DESBLOQUEAR))
        temTela = false // removido antes de a resposta chegar
        vm.responder(true)
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = AvisoDoBloqueio.DESATIVADO), vm.estado.value)
        assertFalse(prefs.ligado)
        assertTrue(prefs.desativacaoPorAvisar)
    }

    @Test
    fun desligarComBloqueioDeTelaRemovidoNaConfirmacaoMantemOAviso() {
        prefs.ligado = true
        val vm = novo()
        assertTrue(vm.pedir(Pedido.DESLIGAR))
        vm.aoSair()
        temTela = false // removido durante a confirmação
        relogio += 60_000
        vm.aoEntrar() // a volta detecta a remoção e mostra o aviso
        assertEquals(AvisoDoBloqueio.DESATIVADO, vm.estado.value.aviso)
        // A resposta da confirmação chega depois e não fecha o aviso no lugar da pessoa.
        vm.responder(true)
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = AvisoDoBloqueio.DESATIVADO), vm.estado.value)
        vm.fecharAviso()
        assertNull(vm.estado.value.aviso)
    }

    @Test
    fun avisoDeDesativacaoReapareceAteSerFechado() {
        prefs.ligado = true
        temTela = false
        val vm = novo()
        assertEquals(AvisoDoBloqueio.DESATIVADO, vm.estado.value.aviso)
        // Mesmo com o aviso já dado, a abertura seguinte mostra de novo até a pessoa confirmar.
        val deNovo = novo()
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = AvisoDoBloqueio.DESATIVADO), deNovo.estado.value)
        deNovo.fecharAviso()
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = null), deNovo.estado.value)
        assertFalse(prefs.desativacaoPorAvisar)
        assertEquals(EstadoDoBloqueio(ligado = false, bloqueado = false, aviso = null), novo().estado.value)
    }
}
