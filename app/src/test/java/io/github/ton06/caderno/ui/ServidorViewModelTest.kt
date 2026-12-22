package io.github.ton06.caderno.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.CofreDeTeste
import io.github.ton06.caderno.dados.Configuracao
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.rede.AbrirConexao
import io.github.ton06.caderno.rede.ClienteMemos
import io.github.ton06.caderno.rede.Confianca
import io.github.ton06.caderno.rede.ServidorFalso
import io.github.ton06.caderno.rede.ServidorFalso.Companion.recurso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ServidorViewModelTest {
    private val prefs = ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("t", Context.MODE_PRIVATE)
    private lateinit var config: Configuracao
    private lateinit var vm: ServidorViewModel
    private var versao = "26.11.3"
    private var notasNoAparelho = 0
    private val movidasPara = mutableListOf<String>()
    private val servidor = ServidorFalso(https = true) { p ->
        when (p.caminho) {
            "/api/instance/profile" -> 200 to """{"version":"$versao"}"""
            "/api/auth/signin" -> if (p.corpo.contains("\"certa\"")) {
                200 to """{"user":{"name":"users/ana","username":"ana"},"accessToken":"curto"}"""
            } else {
                400 to "{}"
            }
            "/api/users/ana/personalAccessTokens" -> 200 to """{"token":"memos_pat_novo"}"""
            "/api/auth/me" -> if (p.autorizacao == "Bearer memos_pat_bom") 200 to """{"user":{"username":"ana"}}""" else 401 to "{}"
            else -> 404 to "{}"
        }
    }

    @Before
    fun abrir() {
        val d = UnconfinedTestDispatcher()
        Dispatchers.setMain(d)
        config = Configuracao(prefs, CofreDeTeste())
        vm = ServidorViewModel(
            config, { url, ca -> ClienteMemos(url, AbrirConexao.https(Confianca.fabrica(ca))) }, d,
            notasDoAparelho = { notasNoAparelho },
            moverParaServidor = { movidasPara += it },
        )
    }

    @After
    fun fechar() {
        servidor.close()
        Dispatchers.resetMain()
    }

    private fun preencher(senha: String = "certa", ca: Boolean = true) {
        vm.editar { it.copy(endereco = servidor.url, usuario = "ana", senha = senha) }
        if (ca) vm.importarCa("ca.pem", recurso("ca.pem"))
    }

    @Test
    fun httpRecusado() {
        vm.editar { it.copy(endereco = "http://exemplo", usuario = "ana", senha = "certa") }
        vm.conectar()
        assertEquals("Use um endereço https://.", vm.formulario.value.erro)
        assertEquals(ESPACO_APARELHO, config.espacoAtivo.value)
    }

    @Test
    fun semCaFalhaComCaConecta() {
        preencher(ca = false)
        vm.conectar()
        assertEquals("O certificado do servidor não é confiável. Importe a CA do servidor.", vm.formulario.value.erro)
        vm.importarCa("ca.pem", recurso("ca.pem"))
        vm.editar { it.copy(senha = "certa") } // a senha é limpa depois de cada falha
        vm.conectar()
        assertTrue(vm.formulario.value.conectado)
        val ativo = config.servidorAtivo()!!
        assertEquals("ana", ativo.usuario)
        assertTrue(ativo.temCa)
        assertEquals("memos_pat_novo", config.token(ativo.espaco))
    }

    @Test
    fun senhaNaoFicaGravadaNemNoFormulario() {
        preencher()
        vm.conectar()
        assertEquals("", vm.formulario.value.senha)
        assertFalse(prefs.all.values.joinToString().contains("certa"))
    }

    @Test
    fun senhaErradaLimpaASenha() {
        preencher(senha = "errada")
        vm.conectar()
        assertEquals("Usuário ou senha incorretos.", vm.formulario.value.erro)
        assertEquals("", vm.formulario.value.senha)
        assertNull(config.servidorAtivo())
    }

    @Test
    fun tokenInvalido() {
        preencher()
        vm.editar { it.copy(modo = ModoDeEntrada.TOKEN, token = "memos_pat_ruim") }
        vm.conectar()
        assertEquals("Token inválido ou expirado.", vm.formulario.value.erro)
        assertNull(config.servidorAtivo())
    }

    @Test
    fun tokenBom() {
        preencher()
        vm.editar { it.copy(modo = ModoDeEntrada.TOKEN, token = " memos_pat_bom ") }
        vm.conectar()
        assertEquals("memos_pat_bom", config.token(config.servidorAtivo()!!.espaco))
    }

    @Test
    fun versaoDiferenteAvisaMasConecta() {
        versao = "26.10.0"
        preencher()
        vm.conectar()
        assertTrue(vm.formulario.value.conectado)
        assertTrue(vm.formulario.value.aviso!!.contains("26.10.0"))
    }

    @Test
    fun perguntaUmaVezSeEnviaAsNotasDoAparelho() {
        notasNoAparelho = 3
        preencher()
        vm.conectar()
        assertEquals(3, vm.formulario.value.perguntaEnvio)
        vm.responderEnvio(true)
        assertNull(vm.formulario.value.perguntaEnvio)
        assertEquals(listOf(config.servidorAtivo()!!.espaco), movidasPara)
        vm.recomecar()
        preencher()
        vm.conectar()
        assertNull(vm.formulario.value.perguntaEnvio)
    }

    @Test
    fun recusarMantemNoAparelho() {
        notasNoAparelho = 2
        preencher()
        vm.conectar()
        vm.responderEnvio(false)
        assertTrue(movidasPara.isEmpty())
        assertTrue(config.perguntouEnvio(config.servidorAtivo()!!.espaco))
    }

    @Test
    fun caInvalida() {
        vm.importarCa("foto.jpg", byteArrayOf(1, 2, 3))
        assertEquals("O arquivo não contém um certificado válido (PEM ou DER).", vm.formulario.value.erro)
        assertNull(vm.formulario.value.ca)
    }
}
