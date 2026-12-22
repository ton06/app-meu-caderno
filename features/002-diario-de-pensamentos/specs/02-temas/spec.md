# Spec 02: temas

- Funcionalidade: [002-diario-de-pensamentos](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H4
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

A pessoa escolhe entre 13 aparências, inclusive duas de papel, e o texto continua legível em todas.

## Requisitos

- **R1**: a tela Aparência deve oferecer Sistema, Claro, Escuro, Preto, Rosa, Lavanda, Oceano, Pôr do sol, Menta, Pêssego, Azul-bebê, Diário de papel e Papel antigo, cada um com uma amostra das cores e a escolha atual marcada.
- **R2**: a escolha deve valer na hora e continuar depois de reabrir o app; quem já tinha um tema continua com ele.
- **R3**: Sistema deve usar Claro ou Escuro, conforme o telefone.
- **R4**: em todos os temas, o texto deve ter contraste mínimo de 4,5:1 com o fundo em que aparece.
- **R5**: no Diário de papel, a pauta e a margem ficam sempre ligadas; no Papel antigo, sempre desligadas. Nos dois, a opção "Papel de carta" aparece desativada e com o motivo.
- **R6**: ao sair de um tema de papel, "Papel de carta" deve voltar à escolha que a pessoa tinha feito.
- **R7**: no Diário de papel, a letra deve ter serifa.
- **R8**: os ícones da barra de status devem ser claros nos temas escuros e escuros nos claros.

## Cenários de aceite

- **A1** (R1, R2): dado o tema Claro, quando a pessoa toca em Rosa, então Rosa fica marcado, as cores mudam e continuam depois de reabrir.
- **A2** (R2): dado um aparelho com o tema Escuro escolhido na versão 0.1.0, quando o app é atualizado, então continua em Escuro.
- **A3** (R3): dado Sistema, quando o telefone está no modo escuro, então o app usa o Escuro.
- **A4** (R4): dado cada um dos temas, quando se mede o contraste dos textos, então nenhum fica abaixo de 4,5:1.
- **A5** (R5, R6): dada a opção "Papel de carta" desligada, quando a pessoa escolhe Diário de papel, então a opção aparece ligada e desativada, com o motivo; quando volta para Claro, aparece desligada e ativa.
- **A6** (R5): dada a opção ligada, quando a pessoa escolhe Papel antigo, então aparece desligada e desativada.
- **A7** (R7, R8): conferido no telefone, no Diário de papel e no Preto.

## Dependências externas

Nenhuma.

## Fora do escopo desta spec

- Temas criados pela pessoa e ícone por tema.
- Contraste sobre os planos de fundo, que são imagens da pessoa.
