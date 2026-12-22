# Spec 04: servidor e entrada

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H3 (escolher servidor e entrar), H5
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

A pessoa aponta o app para o seu Memos, importa a CA do homelab se precisar, entra com senha ou token, e passa a trabalhar no espaço de notas daquele servidor; ou continua só no aparelho.

## Requisitos

- **R1**: o endereço deve ser `https://`; `http://` e endereços inválidos são recusados com uma mensagem.
- **R2**: o app deve conferir `GET /api/instance/profile` e avisar quando a versão não for 26.11.x, sem impedir a conexão.
- **R3**: com usuário e senha, o app entra, cria um token pessoal "Caderno Android" e guarda só esse token.
- **R4**: com token pessoal, o app o confere em `/api/auth/me` antes de guardar.
- **R5**: tokens e certificados importados ficam cifrados por uma chave do Android Keystore e nunca aparecem em log ou mensagem.
- **R6**: a CA importada (PEM ou DER) vale só para o servidor onde foi importada, somada às CAs do sistema.
- **R7**: cada par servidor e usuário tem o seu espaço de notas; conectar ativa esse espaço, e "Só no aparelho" volta ao espaço do aparelho.
- **R8**: sair de um servidor apaga a credencial e volta ao espaço do aparelho, sem apagar as notas do servidor.
- **R9**: erros de entrada aparecem em português: usuário ou senha incorretos, token inválido, servidor inacessível, certificado não confiável, versão diferente.

## Cenários de aceite

- **A1**: dado `http://exemplo`, quando a pessoa tenta conectar, então aparece "Use um endereço https://." e nada é gravado.
- **A2**: dado um servidor com certificado de uma CA própria, quando a pessoa conecta sem importar a CA, então aparece o erro de certificado; depois de importar, conecta.
- **A3**: dados usuário e senha corretos, quando a pessoa entra, então o token pessoal é criado e a senha não fica gravada em lugar nenhum.
- **A4**: dado um token inválido, quando a pessoa entra, então aparece "Token inválido ou expirado." e nada é gravado.
- **A5**: dado um servidor 26.10.0, quando a pessoa conecta, então aparece o aviso de versão e a conexão segue.
- **A6**: dadas notas no espaço de um servidor, quando a pessoa sai e escolhe "Só no aparelho", então vê as notas do aparelho; ao entrar de novo no servidor, as notas dele voltam.

## Fora do escopo

- Sincronização das notas (spec 05).
- Apagar o token pessoal no servidor ao sair: ele pode ser revogado na web do Memos.
