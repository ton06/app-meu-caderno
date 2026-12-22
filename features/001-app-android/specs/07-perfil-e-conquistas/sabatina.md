# Sabatina: spec 07, perfil e conquistas

- Data de início: 2026-12-22
- Status: concluída

Respostas: o dono autorizou seguir as recomendações em todas as specs da funcionalidade 001 (2026-12-22).

## Decisões

- P1: porta fiel de `home-lab/memos-web/gamification.js`: as mesmas 12 conquistas, os 6 níveis, a contagem de palavras, as sequências e a regra de "nova"; os casos de `home-lab/caderno/test_gamification.mjs` viram testes em Kotlin.
- P2: a presença conta por aparelho, como na web: um dia é registrado quando o app aparece na tela, guardado nas preferências do app (máximo de 400 dias).
- P3: a escrita conta as notas do espaço ativo; trocar de servidor troca as estatísticas de escrita, e a presença continua a mesma.
- P4: o perfil é a terceira aba da barra inferior; o nome mostrado é o usuário do servidor ativo, ou "Só no aparelho".

## Rodada 1

❓ **P1** - **Regras**: copiar a lógica da web ou repensar?

➡ Recomendação: copiar, com os testes da web portados. A pessoa vê o mesmo nível nos dois lados.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Presença**: sincronizar os dias de presença com o servidor?

➡ Recomendação: não. Na web a presença também é por aparelho, e o Memos não tem onde guardar isso sem criar notas.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Espaços**: somar as notas de todos os espaços?

➡ Recomendação: só o espaço ativo, que é o que a pessoa está vendo e o que a web vê.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Onde fica**: aba própria?

➡ Recomendação: terceira aba da barra inferior, como a terceira vista da web.

**Resposta:** Siga a recomendação
