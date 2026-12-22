# Spec 01: notas do dia

- Funcionalidade: [002-diario-de-pensamentos](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H1, H2, H3
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

A pessoa começa uma nota com um toque, vê quando cada nota foi escrita e chega às fixadas pelo menu da base.

## Requisitos

- **R1**: a aba Notas deve ter um botão flutuante de +, anunciado como "Nova nota", que abre o editor vazio. Ele não aparece nas outras abas nem com o editor aberto.
- **R2**: ao abrir o editor, de qualquer ponto da lista, ele deve ficar visível e pronto para digitar.
- **R3**: o editor fechado não deve ocupar espaço na lista; "No que você está pensando?" aparece só como dica no editor vazio.
- **R4**: o cartão deve mostrar a data e a hora de criação, sempre completas, na forma "22 de dez. de 2026 às 14:35". Editar ou fixar não muda o que ele mostra.
- **R5**: o menu da base deve ter Notas, Fixadas, Calendário e Perfil, nessa ordem, e a aba Notas não tem mais os botões "Todas" e "Fixadas".
- **R6**: a aba Fixadas deve mostrar só as notas fixadas, da mais nova para a mais antiga, com a busca.
- **R7**: editar uma nota pela aba Fixadas deve abrir o editor na aba Notas.
- **R8**: o símbolo de nota fixada deve ser um alfinete, no cartão e na aba.

## Cenários de aceite

- **A1** (R1, R3): dado o app aberto em Notas, quando a pessoa toca no +, então o editor abre com a dica e o + some; quando cancela, o + volta.
- **A2** (R2): dada uma lista longa rolada até o fim, quando a pessoa toca no +, então o editor aparece na tela.
- **A3** (R4): dada uma nota criada em 5 de dezembro de 2025 às 9h05 e editada depois, quando a lista abre, então o cartão mostra "5 de dez. de 2025 às 09:05".
- **A4** (R5, R6, R8): dada uma nota fixada e outra não, quando a pessoa toca em Fixadas, então vê só a fixada, com o alfinete, e não vê o +.
- **A5** (R6, vazio): dado que nada está fixado, quando a pessoa toca em Fixadas, então vê "Ainda não há notas fixadas.".
- **A6** (R7): dada uma nota fixada, quando a pessoa toca em Editar na aba Fixadas, então o editor abre com ela na aba Notas.
- **A7** (R6): dada uma nota fixada "Ação" e outra fixada "Feira", quando a pessoa busca "acao" em Fixadas, então vê só "Ação".

## Dependências externas

Nenhuma.

## Fora do escopo desta spec

- Temas (02), foto (03), nome e logo (04).
- Criar uma nota já fixada.
