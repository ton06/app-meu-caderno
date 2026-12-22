package io.github.ton06.caderno.rede

/**
 * Erros com mensagem fixa em português. Nunca carregam a resposta do servidor
 * nem o token (princípio 5), por isso não guardam causa.
 */
sealed class ErroDoServidor(mensagem: String) : Exception(mensagem) {
    data object CredenciaisIncorretas : ErroDoServidor("Usuário ou senha incorretos.")
    data object TokenInvalido : ErroDoServidor("Token inválido ou expirado.")
    data object Inacessivel : ErroDoServidor("Não foi possível conectar ao servidor.")
    data object CertificadoNaoConfiavel :
        ErroDoServidor("O certificado do servidor não é confiável. Importe a CA do servidor.")
    data object NaoEhMemos : ErroDoServidor("O endereço não parece ser um servidor Memos.")
    data object SemPermissao : ErroDoServidor("Sua conta não tem permissão para fazer isso.")
    data object NaoEncontrada : ErroDoServidor("Esta nota não foi encontrada.")
    data object JaExiste : ErroDoServidor("Esta nota já existe no servidor.")
    data class Http(val status: Int) : ErroDoServidor("Não foi possível concluir a operação (HTTP $status).")

    override fun fillInStackTrace(): Throwable = this
}
