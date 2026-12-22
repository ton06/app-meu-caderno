# Sabatina: spec 05, sincronização

- Data de início: 2026-12-22
- Status: concluída

Respostas: o dono autorizou seguir as recomendações em todas as specs da funcionalidade 001 (2026-12-22).

Fatos conferidos num Memos 26.11.3 em container:
- `POST /api/memos?memoId=<id>` aceita o id do cliente; repetir o id responde "já existe" (409); depois de excluída, o id pode ser usado de novo;
- `createTime` enviado na criação é respeitado; `pinned` é ignorado na criação e precisa de um `PATCH` depois;
- o `updateTime` **não muda** quando a nota é editada por `PATCH` (testado com 2 s entre as edições);
- notas arquivadas somem da lista padrão, e `GET /api/memos/{id}` devolve `state: ARCHIVED`; nota excluída responde 404.

## Decisões

- P1: a versão remota guardada é uma impressão (SHA-256) do conteúdo e da fixação, não o `updateTime`, que o servidor não atualiza.
- P2: conflito (as duas pontas mudaram desde a última sincronização): vale a mais recente entre a edição local e o `updateTime` remoto. Como o servidor não atualiza essa data, na prática a local vence; a outra versão vira uma nota nova com a tag `#cópia-em-conflito` no fim, visível e buscável nos dois lados. Conteúdo igual nas duas pontas não é conflito.
- P3: nota excluída ou arquivada no servidor sai do aparelho, a não ser que tenha edição local pendente: aí ela volta ao servidor (princípio 1).
- P4: exclusão offline contra edição remota: a edição vence, a nota volta e aparece o aviso "Uma nota excluída sem conexão foi editada em outro lugar e voltou.".
- P5: gatilhos com o WorkManager: um trabalho único com rede obrigatória, disparado ao abrir o app, ao puxar a lista e depois de cada alteração (roda quando a rede volta, mesmo com o app fechado), e um periódico de 15 minutos.
- P6: indicador no cabeçalho: "N pendentes" enquanto houver alterações não enviadas, e "Sincronizando…" durante a execução; o último erro aparece como mensagem.
- P7: ao conectar um servidor pela primeira vez com notas no espaço do aparelho, o app pergunta uma vez "Enviar as N notas deste aparelho para o servidor?". Sim move as notas para o espaço do servidor; Não as mantém no aparelho.
- P8: teste de integração contra um Memos 26.11.3 de verdade no CI (contêiner de serviço), além dos testes contra um servidor falso em memória.

## Rodada 1

❓ **P1** - **Como saber se o servidor mudou**: o `updateTime` não muda nas edições. Usar o quê?

➡ Recomendação: uma impressão do conteúdo e da fixação. Detecta qualquer mudança que importa para o app, sem depender do relógio do servidor.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Marca da cópia em conflito**: prefixo no texto, tag ou campo só do app?

➡ Recomendação: a tag `#cópia-em-conflito` no fim do texto. Aparece na web também, e dá para achar todas pela busca.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Excluída ou arquivada no servidor**: o que fazer com a cópia do aparelho?

➡ Recomendação: tirar do aparelho, exceto quando há edição local pendente, que volta ao servidor.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Aviso da nota que voltou**: mostrar aviso?

➡ Recomendação: sim, uma mensagem curta, como decidido na funcionalidade (P13).

**Resposta:** Siga a recomendação

---

❓ **P5** - **Gatilhos**: um serviço próprio ou o WorkManager?

➡ Recomendação: WorkManager. Ele já sabe esperar a rede, sobrevive ao app fechado e respeita a bateria.

**Resposta:** Siga a recomendação

---

❓ **P6** - **Indicador**: onde mostrar as pendências?

➡ Recomendação: no cabeçalho, ao lado da conta, só quando houver pendências ou sincronização em curso.

**Resposta:** Siga a recomendação

---

❓ **P7** - **Notas do aparelho ao conectar**: copiar ou mover?

➡ Recomendação: mover. Copiar deixaria duas notas iguais em espaços diferentes.

**Resposta:** Siga a recomendação

---

❓ **P8** - **Servidor de verdade no CI**: vale o tempo a mais?

➡ Recomendação: sim. O servidor falso só repete o que eu acho que o Memos faz; o fato do `updateTime` só apareceu no servidor real.

**Resposta:** Siga a recomendação
