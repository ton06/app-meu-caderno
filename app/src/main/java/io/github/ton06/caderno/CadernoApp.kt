package io.github.ton06.caderno

import android.app.Application
import android.content.Context
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.CofreKeystore
import io.github.ton06.caderno.dados.CacheDeFundos
import io.github.ton06.caderno.dados.Configuracao
import io.github.ton06.caderno.dados.FotoDePerfil
import io.github.ton06.caderno.dados.PreferenciaDeBloqueio
import io.github.ton06.caderno.dados.PreferenciasDeAparencia
import io.github.ton06.caderno.rede.ApiDeFundos
import io.github.ton06.caderno.rede.ClienteFundos
import java.io.File
import io.github.ton06.caderno.dados.PresencaNoAparelho
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.rede.AbrirConexao
import io.github.ton06.caderno.rede.ClienteMemos
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.rede.Confianca
import io.github.ton06.caderno.sinc.Agendador
import io.github.ton06.caderno.sinc.Sincronizacao

/** Monta as dependências do app uma vez só, sem framework de injeção. */
class CadernoApp : Application() {
    val banco: BancoCaderno by lazy { BancoCaderno.abrir(this) }
    val agendador: Agendador by lazy { Agendador(this) }
    val notas: RepositorioDeNotas by lazy {
        RepositorioDeNotas(banco.notas(), aoMudar = { espaco -> if (espaco != ESPACO_APARELHO) agendador.agora() })
    }
    val sincronizacao: Sincronizacao by lazy {
        Sincronizacao(configuracao, banco.notas()) { espaco ->
            val servidor = configuracao.servidores.value.firstOrNull { it.espaco == espaco }
            val token = configuracao.token(espaco)
            if (servidor == null || token == null) null else cliente(servidor.url, configuracao.ca(espaco), token)
        }
    }
    val configuracao: Configuracao by lazy {
        Configuracao(getSharedPreferences("servidores", Context.MODE_PRIVATE), CofreKeystore())
    }

    val presenca: PresencaNoAparelho by lazy { PresencaNoAparelho(getSharedPreferences("presenca", Context.MODE_PRIVATE)) }

    val aparencia: PreferenciasDeAparencia by lazy { PreferenciasDeAparencia(getSharedPreferences("aparencia", Context.MODE_PRIVATE)) }
    val bloqueio: PreferenciaDeBloqueio by lazy { PreferenciaDeBloqueio(getSharedPreferences("bloqueio", Context.MODE_PRIVATE)) }
    val fundos: CacheDeFundos by lazy { CacheDeFundos(File(filesDir, "fundos")) }
    val foto: FotoDePerfil by lazy { FotoDePerfil(File(filesDir, "perfil")) }

    /** Galeria de planos de fundo do servidor do espaço, com o token do cofre. */
    fun galeria(espaco: String): ApiDeFundos? {
        val servidor = configuracao.servidores.value.firstOrNull { it.espaco == espaco } ?: return null
        val token = configuracao.token(espaco) ?: return null
        return ClienteFundos(servidor.url, AbrirConexao.https(Confianca.fabrica(configuracao.ca(espaco))), token)
    }

    fun cliente(url: String, ca: ByteArray?, token: String? = null): ClienteMemos =
        ClienteMemos(url, AbrirConexao.https(Confianca.fabrica(ca)), token)
}
