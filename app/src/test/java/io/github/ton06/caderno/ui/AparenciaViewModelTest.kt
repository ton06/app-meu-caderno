package io.github.ton06.caderno.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.CacheDeFundos
import io.github.ton06.caderno.dados.PreferenciasDeAparencia
import io.github.ton06.caderno.dominio.Alvo
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
import io.github.ton06.caderno.rede.ApiDeFundos
import io.github.ton06.caderno.rede.ErroDoServidor
import io.github.ton06.caderno.rede.Fundo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Galeria em memória; `fora` simula o aparelho sem rede. */
private class GaleriaFalsa(var existe: Boolean = true) : ApiDeFundos {
    val imagens = linkedMapOf<String, Pair<String, ByteArray>>()
    var fora = false
    var envios = 0
    private var proximo = 0

    private fun rede() { if (fora) throw ErroDoServidor.Inacessivel }

    fun adicionar(nome: String, bytes: ByteArray): Fundo {
        val id = "%032x.png".format(++proximo)
        imagens[id] = nome to bytes
        return Fundo(id, nome)
    }

    override fun disponivel(): Boolean { rede(); return existe }
    override fun listar(): List<Fundo> { rede(); return imagens.map { (id, v) -> Fundo(id, v.first) } }
    override fun baixar(id: String): ByteArray { rede(); return imagens[id]?.second ?: throw ErroDoServidor.FundoNaoEncontrado }
    override fun enviar(nome: String, imagem: ByteArray): Fundo { rede(); envios++; return adicionar(nome, imagem) }
    override fun excluir(id: String) { rede(); imagens.remove(id) }
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AparenciaViewModelTest {
    @get:Rule
    val pasta = TemporaryFolder()

    private val d = UnconfinedTestDispatcher()
    private val prefs = PreferenciasDeAparencia(
        ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("aparencia-vm", Context.MODE_PRIVATE),
    )
    private lateinit var cache: CacheDeFundos
    private val galeria = GaleriaFalsa()
    private val espaco = MutableStateFlow("servidor:a")
    private val praia = byteArrayOf(1, 2, 3)

    private fun vm() = AparenciaViewModel(prefs, cache, espaco, { if (it == ESPACO_APARELHO) null else galeria }, d)

    @Before
    fun abrir() {
        Dispatchers.setMain(d)
        cache = CacheDeFundos(pasta.root)
    }

    @After
    fun fechar() = Dispatchers.resetMain()

    @Test
    fun temaEscolhidoContinuaDepoisDeReabrir() {
        vm().tema(Tema.ESCURO)
        assertEquals(Tema.ESCURO, vm().estado.value.tema)
    }

    @Test
    fun fundoAplicadoApareceSemRede() {
        val fundo = galeria.adicionar("Praia", praia)
        val v = vm()
        assertEquals(EstadoDaGaleria.DISPONIVEL, v.estado.value.galeria)
        v.aplicar(Alvo.PAGINA, fundo)
        assertEquals(fundo.id, prefs.fundo("servidor:a", Alvo.PAGINA))

        galeria.fora = true
        val reaberto = vm()
        assertEquals(EstadoDaGaleria.INACESSIVEL, reaberto.estado.value.galeria)
        assertArrayEquals(praia, reaberto.estado.value.imagens[Alvo.PAGINA])
    }

    @Test
    fun fundoQueSumiuDaGaleriaEDesfeito() = runTest(d) {
        val fundo = galeria.adicionar("Praia", praia)
        vm().aplicar(Alvo.EDITOR, fundo)
        galeria.imagens.clear()
        val mensagens = mutableListOf<String>()
        val v = AparenciaViewModel(prefs, cache, espaco, { galeria }, d)
        backgroundScope.launch(d) { v.mensagens.collect { mensagens += it } }
        assertNull(v.estado.value.imagens[Alvo.EDITOR])
        assertNull(prefs.fundo("servidor:a", Alvo.EDITOR))
        assertEquals(listOf(AparenciaViewModel.FUNDO_SUMIU), mensagens)
    }

    @Test
    fun imagemDeOnzeMegaNaoEEnviada() {
        val v = vm()
        v.enviar("grande.png") { ByteArray(11 * 1024 * 1024).inputStream() }
        assertEquals("O limite por imagem é 10 MB.", v.estado.value.erro)
        assertEquals(0, galeria.envios)
    }

    @Test
    fun enviadaViraOFundoDaPagina() {
        val v = vm()
        v.enviar("Praia.png") { praia.inputStream() }
        val id = v.estado.value.escolhidos[Alvo.PAGINA]!!
        assertTrue(v.estado.value.fundos.any { it.id == id })
        assertArrayEquals(praia, cache.ler("servidor:a", id))
        assertEquals("Praia.png enviado e aplicado neste dispositivo.", v.estado.value.aviso)
    }

    @Test
    fun excluirOEscolhidoTiraOFundo() {
        val fundo = galeria.adicionar("Praia", praia)
        val v = vm()
        v.aplicar(Alvo.PAGINA, fundo)
        v.excluir(fundo)
        assertNull(v.estado.value.escolhidos[Alvo.PAGINA])
        assertTrue(v.estado.value.fundos.isEmpty())
    }

    @Test
    fun servidorSemGaleriaESemServidor() {
        galeria.existe = false
        val v = vm()
        assertEquals(EstadoDaGaleria.AUSENTE, v.estado.value.galeria)
        espaco.value = ESPACO_APARELHO
        assertEquals(EstadoDaGaleria.SEM_SERVIDOR, v.estado.value.galeria)
    }
}
