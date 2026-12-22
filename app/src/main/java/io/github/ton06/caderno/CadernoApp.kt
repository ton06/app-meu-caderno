package io.github.ton06.caderno

import android.app.Application
import android.content.Context
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.CofreKeystore
import io.github.ton06.caderno.dados.Configuracao
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.rede.AbrirConexao
import io.github.ton06.caderno.rede.ClienteMemos
import io.github.ton06.caderno.rede.Confianca

/** Monta as dependências do app uma vez só, sem framework de injeção. */
class CadernoApp : Application() {
    val banco: BancoCaderno by lazy { BancoCaderno.abrir(this) }
    val notas: RepositorioDeNotas by lazy { RepositorioDeNotas(banco.notas()) }
    val configuracao: Configuracao by lazy {
        Configuracao(getSharedPreferences("servidores", Context.MODE_PRIVATE), CofreKeystore())
    }

    fun cliente(url: String, ca: ByteArray?, token: String? = null): ClienteMemos =
        ClienteMemos(url, AbrirConexao.https(ca?.let { Confianca.fabrica(it) }), token)
}
