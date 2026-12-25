# Spec 02: rascunho do editor

- Funcionalidade: [003-bloqueio-do-app](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H3
- Critérios de sucesso: C4 e a parte de rascunhos de C10
- Criada em: 2026-12-24

Decisões desta spec: [sabatina](sabatina.md). Todas são **assumidas**: recomendações da arquitetura, sem resposta do usuário.

## Objetivo

Quem está escrevendo pode sair do app, ou tê-lo encerrado, e encontrar o texto no editor ao voltar. Ele só vira nota quando a pessoa guardar. Vale com ou sem o bloqueio.

## Requisitos

- **R1**: ao sair de primeiro plano com texto não guardado, de nota nova ou existente, o sistema deve preservá-lo como rascunho no aparelho, sem ação da pessoa.
- **R2**: ao reabrir depois de encerrado, o sistema deve abrir o editor com o texto idêntico ao preservado, ligado à mesma nota (ou como nota nova), com o cursor no fim e a barra de formatação recolhida (P6, assumida).
- **R3**: durante a escrita, o sistema deve preservar o texto em até 1 segundo depois da última mudança, mesmo sem a pessoa sair do app (P4, assumida).
- **R4**: o rascunho não deve aparecer como nota na lista, na busca, no calendário, no perfil nem na contagem de pendentes, e não deve ser enviado ao servidor.
- **R5**: guardar deve gravar a nota e apagar o rascunho como uma operação só: uma interrupção nunca deixa os dois, nem nenhum.
- **R6**: cancelar, confirmar o descarte ao abrir outra nota ou excluir a nota em edição deve apagar o rascunho (P5, assumida).
- **R7**: cada espaço deve ter no máximo um rascunho. Trocar de espaço com texto não guardado deve preservá-lo no espaço de origem, fechar o editor e avisar "O texto não guardado ficou como rascunho no espaço anterior." (P3 e L4, assumidas).
- **R8**: voltar a um espaço deve restaurar o rascunho dele, e guardar deve gravar sempre no espaço em que o texto foi escrito (L4, assumida).
- **R9**: se a nota original não existir mais, o sistema deve tratar o texto como nota nova e avisar: ao restaurar, "A nota original foi excluída; o texto voltou como nota nova."; ao guardar com o editor já aberto, "A nota original foi excluída; o texto virou uma nota nova." (P1 e L3, assumidas).
- **R10**: se o conteúdo da nota original mudou desde o início da edição, guardar deve deixar o texto do editor na nota, manter a outra versão como cópia com `#cópia-em-conflito` e avisar "Nota atualizada. A outra versão virou uma cópia com #cópia-em-conflito." Se as duas versões forem iguais, não deve criar cópia (P2 e L3, assumidas).
- **R11**: editor aberto sem mudança não deve gerar rascunho (P7, assumida).
- **R12**: pedir para abrir uma nota antes de a restauração terminar não deve sobrescrever o rascunho; vale a pergunta de descarte que já existe.
- **R13**: se a gravação do rascunho falhar, o texto deve continuar no editor, com o aviso "Não foi possível preservar o rascunho neste aparelho." (P9, assumida).
- **R14**: atualizar o app deve conservar todas as notas, sem criar rascunho.

## Cenários de aceite

- **A1** (R1, R2): dado o texto "ideia" numa nota nova, quando a pessoa sai do app, ele é encerrado e reaberto, então o editor abre em "Nova nota" com "ideia", cursor no fim e barra recolhida.
- **A2** (R1, R2): dada a nota "a" alterada para "a b" sem guardar, quando o app é encerrado em segundo plano e reaberto, então o editor abre em "Editar nota" com "a b", e a lista ainda mostra "a".
- **A3** (R3): dado um texto digitado há mais de 1 segundo, quando o app é interrompido sem sair de primeiro plano, então o texto volta ao reabrir.
- **A4** (R4): dado um rascunho num espaço com servidor, quando a sincronização roda, então nada dele chega ao servidor, a contagem de pendentes não muda e nenhuma nota nova aparece.
- **A5** (R5): dado um rascunho restaurado, quando a pessoa guarda e reabre o app, então há exatamente uma nota com o texto e o editor está fechado.
- **A6** (R5, erro): dado um rascunho, quando a operação de guardar é interrompida antes de terminar, então a nota não existe e o rascunho continua.
- **A7** (R6): dado um rascunho, quando a pessoa cancela e reabre o app, então o editor está fechado.
- **A8** (R6): dado um rascunho, quando a pessoa pede outra nota, confirma "Descartar" e reabre o app sem escrever, então o texto descartado não volta.
- **A9** (R6): dado texto não guardado numa nota existente, quando a pessoa exclui essa nota e reabre o app, então o editor está fechado.
- **A10** (R7, R8): dado "x" não guardado em "Só no aparelho", quando a pessoa troca para um servidor, então o editor fecha e ela vê o aviso; quando volta para "Só no aparelho", então "x" está no editor.
- **A11** (R7, R8): dados rascunhos diferentes em dois espaços, quando a pessoa alterna entre eles e guarda em cada um, então cada texto vira nota só no seu espaço.
- **A12** (R9): dado um rascunho de uma nota que a sincronização removeu com o app fechado, quando o app reabre, então o texto está em "Nova nota" e o aviso aparece.
- **A13** (R9): dada uma nota aberta com texto não guardado, quando a sincronização a remove e a pessoa guarda, então o texto vira uma nota nova e o aviso aparece.
- **A14** (R10): dado um rascunho "a b" da nota "a", que passou a "a c" no servidor, quando a pessoa guarda, então a nota fica com "a b", existe uma cópia "a c" com `#cópia-em-conflito` e o aviso aparece.
- **A15** (R10, borda): dado um rascunho "a b" da nota "a", que também passou a "a b", quando a pessoa guarda, então não há cópia.
- **A16** (R11): dada uma nota aberta sem mudança, quando o app é encerrado e reaberto, então o editor está fechado.
- **A17** (R12): dado um rascunho, quando a pessoa pede uma nota nova antes de a restauração terminar, então vê a pergunta de descarte, e "Continuar escrevendo" mostra o rascunho.
- **A18** (R13, erro): dado que o aparelho recusa a gravação, quando a pessoa escreve, então o texto continua no editor, o aviso aparece e o app não fecha.
- **A19** (R14): dadas notas gravadas pela versão anterior, quando o app é atualizado, então todas continuam iguais e o editor está fechado.
- **A20** (R7, R9, borda): dado um rascunho da nota "a" em "Só no aparelho", quando a pessoa envia as notas do aparelho ao servidor e volta para "Só no aparelho", então o texto está em "Nova nota", com o aviso, e não foi ao servidor (P8, assumida).

## Entidades

- **Rascunho**: texto em edição ainda não guardado. Tem o espaço a que pertence, o texto e, quando altera uma nota existente, qual é a nota e o conteúdo dela no início da edição. No máximo um por espaço.

## Dependências externas

Nenhuma. A spec 03, deste repositório, confere depois o cenário conjunto: com o bloqueio ligado, o rascunho não aparece antes do desbloqueio.

## Fora do escopo desta spec

- Tela bloqueada, regra de 30 segundos e autenticação: spec 03.
- Lista de rascunhos, vários rascunhos por espaço ou histórico de versões.
- Sincronizar rascunhos entre aparelhos.
- Pergunta de confirmação em "Cancelar".
- Cifrar o rascunho: ele tem a mesma proteção das notas.
