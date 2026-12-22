package io.github.ton06.caderno.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ton06.caderno.dados.Configuracao
import io.github.ton06.caderno.dominio.Endereco
import io.github.ton06.caderno.dominio.Servidor
import io.github.ton06.caderno.dominio.Versao
import io.github.ton06.caderno.rede.ClienteMemos
import io.github.ton06.caderno.rede.Confianca
import io.github.ton06.caderno.rede.Entrada
import io.github.ton06.caderno.rede.ErroDoServidor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ModoDeEntrada { SENHA, TOKEN }

data class FormularioDoServidor(
    val endereco: String = "",
    val modo: ModoDeEntrada = ModoDeEntrada.SENHA,
    val usuario: String = "",
    val senha: String = "",
    val token: String = "",
    val ca: ByteArray? = null,
    val nomeDaCa: String? = null,
    val conectando: Boolean = false,
    val erro: String? = null,
    val aviso: String? = null,
    val conectado: Boolean = false,
)

class ServidorViewModel(
    private val configuracao: Configuracao,
    private val cliente: (url: String, ca: ByteArray?) -> ClienteMemos,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    val formulario = MutableStateFlow(FormularioDoServidor())
    val servidores = configuracao.servidores
    val espacoAtivo = configuracao.espacoAtivo

    fun editar(mudanca: (FormularioDoServidor) -> FormularioDoServidor) =
        formulario.update { mudanca(it).copy(erro = null) }

    fun importarCa(nome: String, bytes: ByteArray) {
        try {
            Confianca.ler(bytes)
            formulario.update { it.copy(ca = bytes, nomeDaCa = nome, erro = null) }
        } catch (e: Confianca.CertificadoInvalido) {
            formulario.update { it.copy(ca = null, nomeDaCa = null, erro = e.message) }
        }
    }

    fun ativar(espaco: String) = configuracao.ativar(espaco)

    fun sair(espaco: String) = configuracao.sair(espaco)

    fun conectar() {
        val f = formulario.value
        if (f.conectando) return
        val url = when (val e = Endereco.validar(f.endereco)) {
            is Endereco.Invalido -> return formulario.update { it.copy(erro = e.motivo) }
            is Endereco.Valido -> e.url
        }
        formulario.update { it.copy(conectando = true, erro = null, aviso = null) }
        viewModelScope.launch {
            try {
                val (entrada, versao) = withContext(io) {
                    val c = cliente(url, f.ca)
                    val versao = c.versao()
                    val entrada = when (f.modo) {
                        ModoDeEntrada.SENHA -> c.entrarComSenha(f.usuario.trim(), f.senha)
                        ModoDeEntrada.TOKEN -> f.token.trim().let { Entrada(c.conferirToken(it), it) }
                    }
                    entrada to versao
                }
                configuracao.conectar(Servidor(url, entrada.usuario, f.ca != null), entrada.token, f.ca)
                formulario.value = FormularioDoServidor(
                    conectado = true,
                    aviso = avisoDeVersao(versao),
                )
            } catch (e: ErroDoServidor) {
                formulario.update { it.copy(conectando = false, senha = "", erro = e.message) }
            }
        }
    }

    fun recomecar() { formulario.value = FormularioDoServidor() }

    companion object {
        fun avisoDeVersao(versao: String): String? = if (Versao.compativel(versao)) null else
            "Este servidor usa o Memos ${versao.ifEmpty { "de versão desconhecida" }}; o app foi feito para o ${Versao.ALVO}. Algumas funções podem falhar."
    }
}
