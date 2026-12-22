# Sabatina: spec 01, notas do dia

- Data de início: 2026-12-22
- Status: concluída

O dono pediu a implementação completa da funcionalidade 002 (2026-12-22). Os detalhes abaixo não estavam na sabatina dela; foi adotada a recomendação, sem pergunta, e o dono confere no PR.

## Decisões

- P1: com o editor aberto, o botão + some; ele volta ao guardar ou cancelar.
- P2: ao abrir o editor, a lista rola até ele.
- P3: "Editar" na aba Fixadas abre o editor na aba Notas, como já acontece no calendário.
- P4: a busca é uma só para Notas, Fixadas e Calendário, como já era entre Notas e Calendário.
- P5: a aba Fixadas também atualiza ao puxar a lista, e a tecla `/` foca a busca nela.
- P6: o botão "Escrever a primeira nota" continua na lista vazia.
