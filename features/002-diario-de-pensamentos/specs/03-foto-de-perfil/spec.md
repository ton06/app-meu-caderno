# Spec 03: foto de perfil

- Funcionalidade: [002-diario-de-pensamentos](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H5
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

A pessoa põe, troca e remove uma foto sua no perfil, que fica só no aparelho.

## Requisitos

- **R1**: sem foto, tocar no círculo do perfil deve abrir o seletor de fotos do Android, sem pedir permissão de acesso às fotos.
- **R2**: a foto escolhida deve aparecer no círculo do perfil e, com um servidor ativo, no botão da conta.
- **R3**: com foto, tocar no círculo deve oferecer "Trocar foto" e "Remover foto"; removida, volta a inicial.
- **R4**: a foto deve ficar guardada no aparelho e aparecer depois de reabrir o app, com qualquer servidor ativo. Ela não é enviada a lugar nenhum.
- **R5**: a cópia guardada deve ser reduzida, estar na posição certa e não ter os metadados da original.
- **R6**: um arquivo que não é imagem, ou com mais de 30 MB, deve ser recusado com uma mensagem, e a foto anterior continua.

## Cenários de aceite

- **A1** (R1, R2): dado um perfil sem foto, quando a pessoa toca no círculo e escolhe uma foto, então ela aparece no lugar da inicial.
- **A2** (R3): dado um perfil com foto, quando a pessoa toca no círculo e em "Remover foto", então a inicial volta.
- **A3** (R4): dada uma foto escolhida, quando o app reabre, então a foto aparece.
- **A4** (R5): dada uma foto tirada com o telefone de lado e com localização, quando a pessoa a escolhe, então ela aparece em pé e a cópia não tem localização.
- **A5** (R6): dado um perfil com foto, quando a pessoa escolhe um arquivo que não é imagem, então vê "Não foi possível usar esta imagem." e a foto anterior continua.
- **A6** (R6): dada uma foto de mais de 30 MB, quando a pessoa a escolhe, então vê "A foto pode ter no máximo 30 MB.".

## Dependências externas

Nenhuma.

## Fora do escopo desta spec

- Enviar a foto ao servidor ou buscar a que existe lá.
- Recortar a foto dentro do app: o círculo mostra o centro.
