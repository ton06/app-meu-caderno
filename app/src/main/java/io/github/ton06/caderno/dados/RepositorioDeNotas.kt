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
    private val aoMudar: (espaco: String) -> Unit = {},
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
        dao.gravarSemRascunho(nota)
        aoMudar(espaco)
        return nota.paraNota()
    }

    suspend fun rascunho(espaco: String): Rascunho? {
        val r = dao.buscarRascunho(espaco) ?: return null
        if (r.notaId == null) return Rascunho(r.texto, editando = null)
        val nota = dao.buscar(espaco, r.notaId)?.takeUnless { it.excluida }
            ?: return Rascunho(r.texto, editando = null, originalExcluida = true)
        return Rascunho(r.texto, editando = nota.paraNota().copy(conteudo = r.base ?: nota.conteudo))
    }

    /** Grava ou apaga o rascunho; não chama [aoMudar], porque não é mudança de nota. */
    suspend fun preservar(espaco: String, rascunho: Rascunho?) {
        if (rascunho == null) {
            dao.apagarRascunho(espaco)
        } else {
            dao.gravarRascunho(
                RascunhoEntidade(
                    espaco = espaco, notaId = rascunho.editando?.id,
                    base = rascunho.editando?.conteudo, texto = rascunho.texto,
                ),
            )
        }
    }

    /**
     * Com [base], a edição compara versões: nota ausente ou excluída vira nota
     * nova, e conteúdo alterado desde a base vira cópia com a tag de conflito.
     * Sem [base], só altera a nota existente.
     */
    suspend fun editar(espaco: String, id: String, conteudo: String, base: String? = null): Edicao? {
        val texto = conteudo.trim()
        if (texto.isEmpty()) return null
        while (true) {
            val atual = dao.buscar(espaco, id)?.takeUnless { it.excluida }
            if (atual == null) {
                if (base == null) return null
                return criar(espaco, texto)?.let { Edicao.NOTA_NOVA }
            }
            val edicao = dao.editarSemRascunho(
                espaco = espaco, id = id, texto = texto, base = base,
                esperado = atual.atualizadaEm, idDaCopia = novoId(),
                agora = relogio(), pendente = espaco != ESPACO_APARELHO,
            )
            if (edicao != null) {
                aoMudar(espaco)
                return edicao
            }
        }
    }

    suspend fun fixar(espaco: String, id: String, fixada: Boolean): Boolean = alterar(espaco, id) { it.copy(fixada = fixada) }

    suspend fun excluir(espaco: String, id: String) {
        val atual = dao.buscar(espaco, id) ?: return
        if (espaco == ESPACO_APARELHO || atual.versaoRemota == null) {
            dao.apagar(espaco, id)
        } else {
            dao.gravar(atual.copy(excluida = true, pendente = true, atualizadaEm = relogio()))
        }
        aoMudar(espaco)
    }

    suspend fun contar(espaco: String): Int = dao.contar(espaco)

    /** Move as notas do aparelho para o espaço de um servidor (P7 da spec 05). */
    suspend fun moverDoAparelho(destino: String): Int = dao.mover(ESPACO_APARELHO, destino).also { if (it > 0) aoMudar(destino) }

    private suspend fun alterar(espaco: String, id: String, mudanca: (NotaEntidade) -> NotaEntidade): Boolean {
        val atual = dao.buscar(espaco, id)?.takeUnless { it.excluida } ?: return false
        dao.gravar(mudanca(atual).copy(atualizadaEm = relogio(), pendente = espaco != ESPACO_APARELHO))
        aoMudar(espaco)
        return true
    }
}
