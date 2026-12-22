# Spec 08: aparência

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H4 (temas, papel pautado e planos de fundo)
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

O app tem a cara do Caderno web: as mesmas cores claras e escuras, o papel de carta e os planos de fundo da galeria do homelab, também sem rede.

## Requisitos

- **R1**: tema Sistema, Claro ou Escuro, guardado no aparelho, com as cores da web.
- **R2**: "Papel de carta" liga e desliga a pauta e a margem atrás do texto dos cartões e do editor.
- **R3**: com servidor ativo que oferece `/backgrounds`, a tela lista a galeria com miniaturas e permite aplicar uma imagem como fundo geral ou do editor, remover cada fundo, enviar uma imagem (PNG, JPEG ou WebP, até 10 MB) e excluir uma imagem da galeria, com confirmação.
- **R4**: a imagem aplicada fica guardada no aparelho e aparece sem rede; se ela sumir da galeria, a escolha é desfeita com o aviso "O plano de fundo salvo não está mais disponível.".
- **R5**: sem servidor, ou com servidor sem `/backgrounds`, a seção explica por que não há planos de fundo.
- **R6**: erros da galeria em português, sem a resposta do servidor nem o token.

## Cenários de aceite

- **A1**: quando a pessoa escolhe Escuro, então o app troca para as cores escuras da web e continua escuro depois de reabrir.
- **A2**: dada uma imagem aplicada como fundo geral, quando o aparelho fica sem rede e o app reabre, então o fundo aparece.
- **A3**: dada uma imagem de 11 MB, quando a pessoa envia, então aparece "O limite por imagem é 10 MB." e nada é enviado.
- **A4**: dado um servidor sem `/backgrounds` (o Memos responde a página da web), quando a pessoa abre Aparência, então vê "Este servidor não oferece planos de fundo.".

## Fora do escopo

- Galeria no espaço "só no aparelho" (as imagens são do servidor).
