# Sabatina: spec 09, publicação

- Data de início: 2026-12-22
- Status: concluída

Respostas: o dono autorizou seguir as recomendações em todas as specs da funcionalidade 001 (2026-12-22).

## Decisões

- P1: publicar ao empurrar uma tag `vX.Y.Z` que aponta para a `main`; o workflow `publicar` gera o APK assinado e cria a Release com o APK e o SHA-256.
- P2: a versão vem da tag: `versionName` = `X.Y.Z` e `versionCode` = `X*10000 + Y*100 + Z`, sem número para lembrar de subir no código.
- P3: a chave é PKCS12, com uma senha só, e fica nos segredos `CADERNO_KEYSTORE_BASE64`, `CADERNO_KEYSTORE_SENHA` e `CADERNO_KEYSTORE_ALIAS`; ela só existe no runner durante o build e é apagada no fim.
- P4: `scripts/assistente-assinatura.sh` gera a chave fora do repositório (ou usa uma existente), grava os segredos com `gh` e insiste na cópia de segurança.
- P5: sem os segredos, a publicação falha com a instrução do assistente; não sai APK sem assinatura.

## Rodada 1

❓ **P1** - **Gatilho**: tag, botão manual ou cada merge na main?

➡ Recomendação: tag `vX.Y.Z`. Publicar vira um ato pensado, e a tag marca no git o que foi publicado.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Versão**: no `build.gradle.kts` ou derivada da tag?

➡ Recomendação: derivada da tag, com o código calculado. O Android exige que o `versionCode` sempre suba; o cálculo garante isso enquanto as tags sobem.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Chave**: onde fica?

➡ Recomendação: só nos segredos do GitHub e numa cópia de segurança do dono. Nada no git, nada em arquivo do repositório.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Perda da chave**: o que acontece?

➡ Recomendação: avisar com destaque no assistente. Sem a mesma chave o Android recusa a atualização; a pessoa teria de desinstalar, e as notas "só no aparelho" e as pendentes se perderiam.

**Resposta:** Siga a recomendação

---

❓ **P5** - **Sem segredos**: publicar sem assinatura?

➡ Recomendação: não. Falhar com a instrução de rodar o assistente.

**Resposta:** Siga a recomendação
