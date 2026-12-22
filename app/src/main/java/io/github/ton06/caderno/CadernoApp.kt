package io.github.ton06.caderno

import android.app.Application
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas

/** Monta as dependências do app uma vez só, sem framework de injeção. */
class CadernoApp : Application() {
    val banco: BancoCaderno by lazy { BancoCaderno.abrir(this) }
    val notas: RepositorioDeNotas by lazy { RepositorioDeNotas(banco.notas()) }
}
