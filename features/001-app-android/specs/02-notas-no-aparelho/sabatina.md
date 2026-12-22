# Sabatina: spec 02, notas no aparelho

- Data de início: 2026-12-22
- Status: concluída

Respostas: o dono autorizou seguir as recomendações em todas as specs da funcionalidade 001 (2026-12-22).

## Decisões

- P1: banco Room com o esquema completo desde já: espaço, id da nota (UUID, o mesmo id usado depois no Memos), conteúdo, fixada, datas e os campos de sincronização (pendente, excluída, versão remota). Assim a spec 05 não precisa de migração.
- P2: uma tela só: o editor fica no topo da lista, recolhido numa linha "No que você está pensando?", e abre no lugar ao tocar. O cabeçalho do editor é uma linha só: título curto, botão de formatação e salvar.
- P3: o "Carregar mais" da web vira rolagem contínua, porque as notas já estão no aparelho. Registrado como adaptação do princípio 2.
- P4: busca no aparelho, sem diferenciar maiúsculas nem acentos, sobre o conteúdo; tags extraídas com a mesma regra da web e mostradas no cartão. Tocar numa tag busca por ela.
- P5: Markdown renderizado com o mesmo subconjunto da web (títulos 1 a 3, negrito, itálico, código, bloco de código, citação, listas, linha e links http/https/mailto), portado para Kotlin sem biblioteca.
- P6: excluir pede confirmação, como na web. No espaço "só no aparelho" a nota sai do banco; nos espaços de servidor ela fica marcada como excluída até a sincronização (spec 05).

## Rodada 1

❓ **P1** - **Esquema do banco**: o esquema já nasce com os campos de sincronização, mesmo que a sincronização só chegue na spec 05?

➡ Recomendação: sim. Antes da primeira Release não há migração a fazer, mas mudar o esquema depois da spec 09 exige migração testada. Desenhar agora custa pouco.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Telas juntas**: como atender ao pedido de "deixar tudo juntinho" e de um cabeçalho de editor menor?

➡ Recomendação: lista e editor na mesma tela, com o editor recolhido no topo e o cabeçalho numa linha só.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Carregar mais**: manter o botão da web?

➡ Recomendação: não. Com tudo no aparelho, a lista rola sem paginação. A função (ver notas antigas) continua; só o botão some.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Busca e tags**: busca local, sem diferenciar maiúsculas e acentos?

➡ Recomendação: sim. A web diferencia acentos porque depende do filtro do servidor; no aparelho dá para ser mais tolerante sem perder nada.

**Resposta:** Siga a recomendação

---

❓ **P5** - **Markdown**: usar uma biblioteca de Markdown?

➡ Recomendação: não. O subconjunto da web é pequeno, e portá-lo garante que a nota fique igual nos dois lados (princípio 4).

**Resposta:** Siga a recomendação

---

❓ **P6** - **Excluir**: confirmar antes de excluir?

➡ Recomendação: sim, com o mesmo texto da web.

**Resposta:** Siga a recomendação
