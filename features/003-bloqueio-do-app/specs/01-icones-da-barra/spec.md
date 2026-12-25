# Spec 01: ícones da barra

- Funcionalidade: [003-bloqueio-do-app](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H8
- Criada em: 2026-12-24

Decisões desta spec: [sabatina](sabatina.md). Critérios de sucesso cobertos: C11 e C12.

## Objetivo

A pessoa vê as quatro abas da barra inferior como um conjunto e reconhece a escolhida em qualquer tema.

## Requisitos

- **R1**: as abas devem mostrar ícones vetoriais da mesma família, com a mesma área de desenho: folha com lápis em Notas, alfinete em Fixadas, calendário em Calendário e pessoa em Perfil.
- **R2**: cada ícone deve ter contraste mínimo de 3:1 com o fundo imediatamente atrás dele, escolhido ou não, em todos os temas.
- **R3**: o ícone da aba escolhida deve ser preenchido e o das demais, em contorno, para que a seleção se perceba sem a cor.
- **R4**: a barra deve manter a ordem Notas, Fixadas, Calendário e Perfil, os rótulos e o destino de cada aba.
- **R5**: o leitor de tela deve continuar a anunciar cada aba pelo rótulo, uma única vez, com o estado de seleção.
- **R6**: o alfinete do cartão de nota deve permanecer como está.
- **R7**: os ícones devem manter o mesmo tamanho quando a fonte do Android for aumentada.

## Cenários de aceite

- **A1** (R1): dado o app aberto, quando a pessoa olha a barra, então vê os quatro ícones descritos em R1, sem emoji nem caractere de texto no lugar deles.
- **A2** (R2): dado cada um dos temas, quando se mede cada ícone, escolhido e não escolhido, contra o fundo atrás dele, então nenhum contraste fica abaixo de 3:1.
- **A3** (R3): dada cada uma das quatro abas, quando ela é escolhida, então seu ícone fica preenchido e os outros três ficam em contorno, e a diferença se percebe em tons de cinza.
- **A4** (R4): dado o app aberto, quando a pessoa toca em cada aba, então os rótulos estão na ordem de R4 e cada toque abre a mesma tela de antes.
- **A5** (R5): dado o leitor de tela, quando ele percorre a barra, então cada aba é anunciada só pelo rótulo e só a escolhida consta como selecionada.
- **A6** (R6): dada uma nota fixada, quando a pessoa abre Fixadas, então o cartão mostra o mesmo "📌 Fixada" de antes.
- **A7** (R7, borda): dada a fonte do Android em 200%, quando a barra aparece, então os ícones têm o mesmo tamanho que em 100%.

## Dependências externas

Nenhuma.

## Fora do escopo desta spec

- Cores dos temas e da pílula de seleção.
- Outros símbolos do app: alfinete do cartão, botão +, seta de voltar e barra de formatação.
- Bloqueio do app e rascunho do editor (specs 02 e 03).
