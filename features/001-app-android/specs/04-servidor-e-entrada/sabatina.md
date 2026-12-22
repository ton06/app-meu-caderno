# Sabatina: spec 04, servidor e entrada

- Data de início: 2026-12-22
- Status: concluída

Respostas: o dono autorizou seguir as recomendações em todas as specs da funcionalidade 001 (2026-12-22).

Fatos conferidos num Memos 26.11.3 em container:
- a entrada com usuário e senha (`POST /api/auth/signin`) devolve um token de acesso de 15 minutos;
- com ele, `POST /api/users/{usuário}/personalAccessTokens` cria um token pessoal sem validade, aceito como `Bearer` em `/api/auth/me` e `/api/memos`;
- senha errada responde 400; token inválido responde 401.

## Decisões

- P1: com usuário e senha, o app cria um token pessoal com a descrição "Caderno Android" e guarda só o token; a senha nunca é gravada.
- P2: com token, a pessoa cola um token pessoal do Memos, que o app confere em `/api/auth/me`.
- P3: tokens e o certificado da CA ficam cifrados com uma chave AES do Android Keystore; nunca em log nem em mensagem de erro.
- P4: o certificado da CA é escolhido pelo seletor de arquivos do Android (PEM ou DER) e vale só para o servidor em que foi importado, somado às CAs do sistema.
- P5: só `https://`; um endereço `http://` é recusado com explicação.
- P6: versão fora de 26.11.x mostra um aviso, mas deixa conectar.
- P7: o espaço de notas de um servidor é identificado pelo endereço e pelo usuário. Sair de um servidor apaga a credencial do aparelho e volta ao espaço "só no aparelho", mas as notas do espaço ficam, para não perder nada que não sincronizou.
- P8: a configuração fica numa tela "Servidor", aberta pelo cabeçalho; o cabeçalho mostra a inicial da conta ativa ou o aparelho.

## Rodada 1

❓ **P1** - **Senha**: guardar a senha para entrar de novo quando a sessão expirar?

➡ Recomendação: não. O token pessoal não expira e pode ser revogado no Memos; a senha fica só na memória durante a entrada.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Token**: aceitar também o token de acesso curto?

➡ Recomendação: só o token pessoal. O curto expira em 15 minutos e quebraria a sincronização.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Onde guardar**: Keystore direto ou cifrado por uma chave dele?

➡ Recomendação: cifrar com AES-GCM por uma chave do Keystore e guardar o texto cifrado nas preferências (excluídas do backup). É o caminho que a constituição prevê.

**Resposta:** Siga a recomendação

---

❓ **P4** - **CA**: confiar na CA importada para qualquer servidor?

➡ Recomendação: só para o servidor onde ela foi importada.

**Resposta:** Siga a recomendação

---

❓ **P5** - **http**: permitir para testes?

➡ Recomendação: não no app. Os testes usam o cliente direto, sem passar pela tela.

**Resposta:** Siga a recomendação

---

❓ **P6** - **Versão**: bloquear outra versão?

➡ Recomendação: avisar e deixar seguir; a API muda pouco entre versões menores.

**Resposta:** Siga a recomendação

---

❓ **P7** - **Sair**: apagar as notas do servidor ao sair?

➡ Recomendação: não. Apagar só a credencial; as notas pendentes continuam e sincronizam quando a pessoa entrar de novo.

**Resposta:** Siga a recomendação

---

❓ **P8** - **Onde fica a tela**: tela própria ou parte da lista?

➡ Recomendação: tela própria, aberta pelo cabeçalho, para a lista continuar só com notas.

**Resposta:** Siga a recomendação
