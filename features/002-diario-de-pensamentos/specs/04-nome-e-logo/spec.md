# Spec 04: nome e logo

- Funcionalidade: [002-diario-de-pensamentos](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H6
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

A pessoa reconhece o app como um diário, pelo nome e pelo ícone, sem perder nada na atualização.

## Requisitos

- **R1**: o topo do app, as configurações do Android e o título das versões publicadas devem mostrar "Meu diário de pensamentos".
- **R2**: embaixo do ícone deve aparecer "Meu diário".
- **R3**: os textos do app que o chamavam de "Caderno" devem falar em diário, exceto os da P1 e da P2 da sabatina.
- **R4**: o ícone deve ser a logo escolhida pelo dono, inteira em qualquer formato de ícone do telefone, e ter uma versão de uma cor só para os ícones temáticos.
- **R5**: a atualização deve ser instalada sobre a 0.1.0, com as mesmas notas e configurações.

## Cenários de aceite

- **A1** (R1): dado o app aberto, então o topo mostra "Meu diário de pensamentos".
- **A2** (R1, R2): dado o app instalado, então o nome do aplicativo é o completo e o do ícone é "Meu diário".
- **A3** (R3): dado um app sem notas, então a lista mostra "Seu diário começa aqui.".
- **A4** (R4): dado o ícone em formato de círculo, quadrado ou gota, então o diário, a fita e o balão aparecem inteiros.
- **A5** (R5): dado o app, então a identificação dele para o Android é a mesma da 0.1.0.

## Dependências externas

Nenhuma.

## Fora do escopo desta spec

- Nome e logo do Caderno web.
- Ícone por tema.
