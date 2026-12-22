# Spec 03: barra de formatação

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H4 (escrita com barra de formatação; atalhos de teclado)
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

Quem escreve no app formata a nota com os mesmos botões e atalhos da web, e o resultado no texto é idêntico.

## Requisitos

- **R1**: a barra deve ter, nesta ordem: negrito, itálico, código em linha, título grande, médio e pequeno, citação, lista com marcadores, lista numerada, bloco de código, link e separador.
- **R2**: cada botão deve alterar o texto e a seleção exatamente como o `applyFormatting` da web, inclusive remover a formatação quando ela já existe.
- **R3**: a barra começa recolhida; o botão "Aa" do cabeçalho a mostra e oculta.
- **R4**: nenhuma edição pode passar de 20.000 caracteres; quando passaria, nada muda e aparece "A nota atingiu o limite de caracteres.".
- **R5**: com teclado físico: `/` fora de um campo de texto foca a busca; Ctrl+N abre uma nota nova; no editor, Ctrl+B e Ctrl+I formatam e Ctrl+Enter guarda.

## Cenários de aceite

- **A1**: dado "abc" com "b" selecionado, quando a pessoa toca em negrito, então o texto vira "a**b**c" com "b" ainda selecionado; tocando de novo, volta a "abc".
- **A2**: dadas duas linhas selecionadas, quando a pessoa toca em lista numerada, então elas viram "1. " e "2. "; tocando de novo, os números saem.
- **A3**: dada uma seleção "site", quando a pessoa toca em link, então o texto vira "[site](https://)" com o cursor depois de "https://".
- **A4**: dada uma nota com 19.999 caracteres, quando a pessoa toca em negrito sem seleção, então nada muda e o aviso aparece.
- **A5**: com teclado físico, quando a pessoa aperta Ctrl+N, então o editor abre vazio; quando digita e aperta Ctrl+Enter, então a nota é guardada.

## Fora do escopo

- Pré-visualização ao vivo enquanto escreve (a web também não tem).
