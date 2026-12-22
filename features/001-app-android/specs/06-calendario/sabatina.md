# Sabatina: spec 06, calendário

- Data de início: 2026-12-22
- Status: concluída

Respostas: o dono autorizou seguir as recomendações em todas as specs da funcionalidade 001 (2026-12-22).

## Decisões

- P1: igual à web: grade do mês começando na segunda-feira, um ponto nos dias com notas, botões de mês anterior, próximo e Hoje; trocar de mês seleciona o dia 1.
- P2: o dia de uma nota é o da criação, no fuso do aparelho, como na web.
- P3: a navegação entre Notas, Calendário (e Perfil, na spec 07) fica numa barra inferior; a busca vale também para as notas do dia.
- P4: editar uma nota a partir do calendário abre o editor na tela de Notas, que é onde o editor mora (tela única da spec 02).

## Rodada 1

❓ **P1** - **Grade**: copiar a grade da web?

➡ Recomendação: sim, inclusive a semana começando na segunda e o comportamento de trocar de mês.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Dia da nota**: criação ou última edição?

➡ Recomendação: criação, como a web (`createTime`).

**Resposta:** Siga a recomendação

---

❓ **P3** - **Navegação**: barra inferior ou abas no topo?

➡ Recomendação: barra inferior, padrão do Material 3 para três destinos e ao alcance do polegar.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Editar pelo calendário**: editor no próprio calendário ou na tela de Notas?

➡ Recomendação: na tela de Notas, para haver um editor só.

**Resposta:** Siga a recomendação
