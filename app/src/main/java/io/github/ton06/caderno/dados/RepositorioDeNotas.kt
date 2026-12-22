package io.github.ton06.caderno.dados

import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Nota
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * Toda alteração passa por aqui e é gravada no banco antes de qualquer envio
 * (princípio 1). Nos espaços de servidor, a alteração fica `pendente` até a
 * sincronização.
 */
class RepositorioDeNotas(
    private val dao: NotaDao,
    private val relogio: () -> Long = System::currentTimeMillis,
    private val novoId: () -> String = { UUID.randomUUID().toString() },
) {
    fun notas(espaco: String): Flow<List<Nota>> = dao.visiveis(espaco).map { lista -> lista.map { it.paraNota() } }

    fun pendentes(espaco: String): Flow<Int> = dao.pendentes(espaco)

    suspend fun criar(espaco: String, conteudo: String): Nota? {
        val texto = conteudo.trim()
        if (texto.isEmpty()) return null
        val agora = relogio()
        val nota = NotaEntidade(
            espaco = espaco, id = novoId(), conteudo = texto, fixada = false,
            criadaEm = agora, atualizadaEm = agora,
            pendente = espaco != ESPACO_APARELHO, excluida = false, versaoRemota = null,
        )
        dao.gravar(nota)
        return nota.paraNota()
    }

    suspend fun editar(espaco: String, id: String, conteudo: String): Boolean {
        val texto = conteudo.trim()
        if (texto.isEmpty()) return false
        return alterar(espaco, id) { it.copy(conteudo = texto) }
    }

    suspend fun fixar(espaco: String, id: String, fixada: Boolean): Boolean = alterar(espaco, id) { it.copy(fixada = fixada) }

    suspend fun excluir(espaco: String, id: String) {
        val atual = dao.buscar(espaco, id) ?: return
        if (espaco == ESPACO_APARELHO || atual.versaoRemota == null) {
            dao.apagar(espaco, id)
        } else {
            dao.gravar(atual.copy(excluida = true, pendente = true, atualizadaEm = relogio()))
        }
    }

    private suspend fun alterar(espaco: String, id: String, mudanca: (NotaEntidade) -> NotaEntidade): Boolean {
        val atual = dao.buscar(espaco, id)?.takeUnless { it.excluida } ?: return false
        dao.gravar(mudanca(atual).copy(atualizadaEm = relogio(), pendente = espaco != ESPACO_APARELHO))
        return true
    }
}
