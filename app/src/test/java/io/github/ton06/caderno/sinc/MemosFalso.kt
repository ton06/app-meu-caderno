package io.github.ton06.caderno.sinc

import io.github.ton06.caderno.rede.ErroDoServidor

/**
 * Memos em memória com os fatos conferidos no 26.11.3: id do cliente aceito,
 * 409 na repetição, `updateTime` que não muda em edição, arquivadas fora da
 * lista. `falharEm` derruba a chamada de número N (a partir de 1) depois de
 * executá-la, como uma conexão que cai antes da resposta.
 */
class MemosFalso(private var relogio: Long = 1_000_000L) : ApiDeNotas {
    val notas = linkedMapOf<String, NotaRemota>()
    var chamadas = 0
    var falharEm: Int? = null

    private fun passo() {
        chamadas++
        relogio += 1_000
    }

    private fun talvezCair() {
        if (falharEm == chamadas) throw ErroDoServidor.Inacessivel
    }

    override fun listar(): List<NotaRemota> {
        passo(); talvezCair()
        return notas.values.filterNot { it.arquivada }
    }

    override fun obter(id: String): NotaRemota? {
        passo(); talvezCair()
        return notas[id]
    }

    override fun criar(id: String, conteudo: String, fixada: Boolean, criadaEm: Long): NotaRemota {
        passo()
        if (id in notas) throw ErroDoServidor.JaExiste
        val nota = NotaRemota(id, conteudo, fixada, criadaEm, relogio)
        notas[id] = nota
        talvezCair()
        return nota
    }

    override fun atualizar(id: String, conteudo: String, fixada: Boolean): NotaRemota {
        passo()
        val atual = notas[id] ?: throw ErroDoServidor.NaoEncontrada
        val nova = atual.copy(conteudo = conteudo, fixada = fixada) // updateTime não muda
        notas[id] = nova
        talvezCair()
        return nova
    }

    override fun excluir(id: String) {
        passo()
        notas.remove(id)
        talvezCair()
    }

    // Ações "da web", fora da API do app.
    fun webCriar(id: String, conteudo: String) { notas[id] = NotaRemota(id, conteudo, false, relogio, relogio) }
    fun webEditar(id: String, conteudo: String) { notas[id] = notas.getValue(id).copy(conteudo = conteudo) }
    fun webFixar(id: String, fixada: Boolean) { notas[id] = notas.getValue(id).copy(fixada = fixada) }
    fun webExcluir(id: String) { notas.remove(id) }
    fun webArquivar(id: String) { notas[id] = notas.getValue(id).copy(arquivada = true) }
}
