package io.github.ton06.caderno.sinc

import io.github.ton06.caderno.dados.NotaDao
import io.github.ton06.caderno.dados.NotaEntidade
import io.github.ton06.caderno.rede.ErroDoServidor
import java.util.UUID

data class ResultadoDaSincronizacao(val enviadas: Int, val recebidas: Int, val copias: Int, val avisos: List<String>)

const val TAG_DE_CONFLITO = "#cópia-em-conflito"
const val AVISO_NOTA_VOLTOU = "Uma nota excluída sem conexão foi editada em outro lugar e voltou."

/**
 * Compara o espaço local com o servidor, nota a nota, pela tabela de decisão
 * do `plan.md` da spec 05. Nenhuma decisão descarta conteúdo: conflito vira
 * cópia, e toda escrita local confere que a linha não mudou desde a leitura.
 * Uma falha de rede interrompe a passada; o que já foi feito fica gravado.
 */
class Sincronizador(
    private val dao: NotaDao,
    private val api: ApiDeNotas,
    private val novoId: () -> String = { UUID.randomUUID().toString() },
) {
    private var enviadas = 0
    private var recebidas = 0
    private var copias = 0
    private val avisos = mutableListOf<String>()

    suspend fun sincronizar(espaco: String): ResultadoDaSincronizacao {
        enviadas = 0; recebidas = 0; copias = 0; avisos.clear()
        val remotas = api.listar().associateBy { it.id }
        val locais = dao.todas(espaco)
        for (l in locais) resolver(l, remotas[l.id])
        for (r in remotas.values) {
            if (locais.none { it.id == r.id } && dao.gravarSeIgual(daRemota(espaco, r), esperado = null)) recebidas++
        }
        // As cópias em conflito criadas nesta passada sobem já.
        for (l in dao.todas(espaco).filter { it.pendente && it.versaoRemota == null && !it.excluida }) resolver(l, null)
        return ResultadoDaSincronizacao(enviadas, recebidas, copias, avisos.toList())
    }

    private suspend fun resolver(l: NotaEntidade, listada: NotaRemota?) {
        val base = l.versaoRemota
        if (base == null) {
            if (l.excluida) {
                dao.apagarSeIgual(l.espaco, l.id, l.atualizadaEm)
                return
            }
            val r = listada ?: try {
                api.criar(l.id, l.conteudo, l.fixada, l.criadaEm).also { enviadas++ }
                null
            } catch (_: ErroDoServidor.JaExiste) {
                api.obter(l.id) // criada numa tentativa que caiu antes da resposta
            }
            if (r == null || r.conteudo == l.conteudo) {
                // Mesmo texto: no máximo a fixação não chegou (o PATCH caiu depois do POST).
                if (r != null && r.fixada != l.fixada) api.atualizar(l.id, l.conteudo, l.fixada)
                dao.marcarEnviada(l.espaco, l.id, impressao(l), l.atualizadaEm)
            } else {
                conflito(l, r)
            }
            return
        }

        // Ausente da lista: confirma antes de concluir que saiu do servidor.
        val r = listada ?: api.obter(l.id)?.takeUnless { it.arquivada }
        val remotaMudou = r != null && impressao(r) != base
        when {
            r == null && l.excluida -> dao.apagarSeIgual(l.espaco, l.id, l.atualizadaEm)
            r == null && l.pendente -> {
                recriar(l)
            }
            r == null -> dao.apagarSeIgual(l.espaco, l.id, l.atualizadaEm)
            l.excluida && !remotaMudou -> {
                api.excluir(l.id)
                enviadas++
                dao.apagarSeIgual(l.espaco, l.id, l.atualizadaEm)
            }
            l.excluida -> {
                if (dao.gravarSeIgual(daRemota(l.espaco, r), l.atualizadaEm)) {
                    recebidas++
                    avisos += AVISO_NOTA_VOLTOU
                }
            }
            !l.pendente -> if (remotaMudou && dao.gravarSeIgual(daRemota(l.espaco, r), l.atualizadaEm)) recebidas++
            !remotaMudou -> {
                api.atualizar(l.id, l.conteudo, l.fixada)
                enviadas++
                dao.marcarEnviada(l.espaco, l.id, impressao(l), l.atualizadaEm)
            }
            impressao(r) == impressao(l) -> dao.marcarEnviada(l.espaco, l.id, impressao(l), l.atualizadaEm)
            else -> conflito(l, r)
        }
    }

    /** Edição local de uma nota que saiu do servidor: ela volta com o mesmo id. */
    private suspend fun recriar(l: NotaEntidade) {
        try {
            api.criar(l.id, l.conteudo, l.fixada, l.criadaEm)
        } catch (_: ErroDoServidor.JaExiste) {
            api.atualizar(l.id, l.conteudo, l.fixada)
        }
        enviadas++
        dao.marcarEnviada(l.espaco, l.id, impressao(l), l.atualizadaEm)
    }

    /** As duas pontas mudaram: a mais recente fica na nota, a outra vira cópia. */
    private suspend fun conflito(l: NotaEntidade, r: NotaRemota) {
        if (l.atualizadaEm >= r.atualizadaEm) {
            api.atualizar(l.id, l.conteudo, l.fixada)
            enviadas++
            dao.marcarEnviada(l.espaco, l.id, impressao(l), l.atualizadaEm)
            copiar(l.espaco, r.conteudo, r.fixada, r.criadaEm)
        } else {
            copiar(l.espaco, l.conteudo, l.fixada, l.criadaEm)
            if (dao.gravarSeIgual(daRemota(l.espaco, r), l.atualizadaEm)) recebidas++
        }
    }

    private suspend fun copiar(espaco: String, conteudo: String, fixada: Boolean, criadaEm: Long) {
        val texto = if (conteudo.trimEnd().endsWith(TAG_DE_CONFLITO)) conteudo else "${conteudo.trimEnd()}\n\n$TAG_DE_CONFLITO"
        dao.gravar(
            NotaEntidade(
                espaco = espaco, id = novoId(), conteudo = texto, fixada = fixada,
                criadaEm = criadaEm, atualizadaEm = System.currentTimeMillis(),
                pendente = true, excluida = false, versaoRemota = null,
            ),
        )
        copias++
    }

    private fun daRemota(espaco: String, r: NotaRemota) = NotaEntidade(
        espaco = espaco, id = r.id, conteudo = r.conteudo, fixada = r.fixada,
        criadaEm = r.criadaEm, atualizadaEm = r.atualizadaEm,
        pendente = false, excluida = false, versaoRemota = impressao(r),
    )

    private fun impressao(r: NotaRemota) = Impressao.de(r.conteudo, r.fixada)
    private fun impressao(l: NotaEntidade) = Impressao.de(l.conteudo, l.fixada)
}
