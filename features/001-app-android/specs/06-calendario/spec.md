# Spec 06: calendário

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H4 (calendário mensal)
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

A pessoa vê, mês a mês, em que dias escreveu, e lê as notas de um dia, como no calendário da web.

## Requisitos

- **R1**: a grade mostra o mês com a semana começando na segunda, o título "Mês de ano" com inicial maiúscula, e marca hoje, o dia selecionado e os dias com notas.
- **R2**: anterior e próximo trocam o mês e selecionam o dia 1; Hoje volta ao mês atual e seleciona hoje.
- **R3**: abaixo da grade, o dia selecionado por extenso, a contagem ("1 nota", "N notas") e as notas do dia, com as mesmas ações do cartão da lista.
- **R4**: a busca filtra as notas do dia; sem resultado, "Nenhuma nota deste dia corresponde à busca."; dia vazio, "Nenhuma nota neste dia.".
- **R5**: uma barra inferior alterna entre Notas e Calendário; editar pelo calendário abre o editor em Notas.

## Cenários de aceite

- **A1**: dado dezembro de 2026, quando a grade abre, então começa com uma célula vazia (o dia 1 é terça) e tem 35 células.
- **A2**: dadas duas notas criadas em 5 de dezembro, quando a pessoa toca no dia 5, então vê "2 notas" e as duas notas.
- **A3**: dado o mês de dezembro, quando a pessoa toca em próximo, então vê "Janeiro de 2027" com o dia 1 selecionado.
- **A4**: dado o dia 5 com uma nota "mercado", quando a busca é "farmácia", então aparece "Nenhuma nota deste dia corresponde à busca.".

## Fora do escopo

- Criar nota com data passada (a web também não permite).
