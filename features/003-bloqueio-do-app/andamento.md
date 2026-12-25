# Andamento: 003-bloqueio-do-app

- Paradas: só no fim
- Agentes ao mesmo tempo: 3
- Situação: em andamento
- Próximo passo: arquitetura divide em specs; depois, spec e plano de cada uma

## Tarefas

Uma linha por acionamento, na ordem. Em `Resultado`, só o fato e o commit, porque a revisão lê este arquivo. `Devoluções` conta quantas vezes a spec já voltou da revisão para a implementação.

| Nº | Spec | Papel | Tarefa | Modelo | Resultado | Devoluções |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | — | produto | definir a funcionalidade | kimi-k3.1-pro | `funcionalidade.md` e `sabatina.md`, commit 7c7a58e | 0 |
| 2 | — | arquitetura | dividir em specs | claude-opus-5-6 | em curso | 0 |

## QA

Uma linha por spec com merge. Em `Resultado`, quantos cenários passaram, falharam e não foram exercidos, ou "pulado" e o motivo. Sem endereço interno nem dado sensível.

| Spec | Deploy | Resultado | Bugs |
| --- | --- | --- | --- |
| — (PR #21) | não há: o APK só sai por tag `v*` | pulado: o merge não publica nada | nenhum |

## Decisões do usuário

- 2026-12-24: pedido: "adicionar autenticação no app diário com digital/padrão no Android" e "deixar os ícones na base com o mesmo padrão visual, o de mensagens fixa está destoando".
- 2026-12-24: parar só no fim; até 3 agentes ao mesmo tempo, com a condução de olho neles.
- 2026-12-24: seguiu com a proposta de uma funcionalidade 003 para o bloqueio por digital/padrão e uma spec separada e pequena para os ícones, com os quatro símbolos da barra trocados por ícones vetoriais da mesma família.
- 2026-12-24: merge do PR #21 (atualização do apm-base) autorizado e feito pela conversa do projeto apm-base, commit d237ba5; CI da main com sucesso (build e fumaca). Vale só para ele; apagar a branch não foi incluído, e os próximos merges dependem do usuário.

## Assumidas

Recomendações do time adotadas sem resposta do usuário.

- Nome da funcionalidade: `003-bloqueio-do-app`. Motivo: descreve a capacidade principal; onde está: nome da pasta e da branch.
- P1: O bloqueio vem desligado, inclusive para quem atualiza; a ativação fica no Perfil e não muda notas nem demais configurações. Motivo e detalhes: `sabatina.md`, P1.
- P2: O desbloqueio aceita digital cadastrada ou o bloqueio de tela do aparelho — desenho, PIN ou senha — sempre com alternativa entre os métodos disponíveis. Motivo e detalhes: `sabatina.md`, P2.
- P3: Sem bloqueio de tela não é possível ativar; sem digital, desenho/PIN/senha bastam, e a pessoa nunca perde acesso às notas por não ter digital. Motivo e detalhes: `sabatina.md`, P3.
- P4: Pede desbloqueio em toda abertura nova do app e ao voltar depois de 30 segundos ou mais fora de primeiro plano; antes disso, retoma sem pedir. Motivo e detalhes: `sabatina.md`, P4.
- P5: Ligar e desligar exigem uma confirmação de identidade bem-sucedida na hora, mesmo se o app acabou de ser desbloqueado. Motivo e detalhes: `sabatina.md`, P5.
- P6: Falha ou cancelamento mantém o app bloqueado, sem mostrar conteúdo; é possível tentar de novo, trocar de método disponível ou sair do app, sem limite próprio de tentativas. Motivo e detalhes: `sabatina.md`, P6.
- P7: Se a digital for removida, o bloqueio de tela continua valendo; se todo bloqueio de tela for removido, o bloqueio do app é desativado com aviso, sem apagar nem reter notas. Motivo e detalhes: `sabatina.md`, P7.
- P8: Com o bloqueio ligado, a lista de apps recentes não mostra o conteúdo e capturas ou gravações de tela do app são impedidas, inclusive depois do desbloqueio. Motivo e detalhes: `sabatina.md`, P8.
- P9: Ao sair de primeiro plano, qualquer texto em edição é preservado como rascunho no aparelho e restaurado no editor; ele não vira nota nem sincroniza sem a ação de guardar. Motivo e detalhes: `sabatina.md`, P9.
- P10: A sincronização em segundo plano continua com o app bloqueado, sem pedir desbloqueio e sem mostrar notas; rascunhos não entram nela. Motivo e detalhes: `sabatina.md`, P10.
- P11: Toda entrada no app passa pelo mesmo bloqueio; os atalhos de teclado só funcionam depois do desbloqueio, e nenhum atalho ou compartilhamento novo será criado. Motivo e detalhes: `sabatina.md`, P11.
- P12: Os quatro ícones terão a mesma família, traço, proporção e tratamento de seleção; Fixadas continua representada por um alfinete e Perfil passa a ser representado por uma pessoa. Motivo e detalhes: `sabatina.md`, P12.
- P13: Ordem, rótulos, ações e alfinete do cartão não mudam; os ícones precisam ser reconhecíveis e legíveis em todos os temas, sem depender só da cor para indicar seleção. Motivo e detalhes: `sabatina.md`, P13.
- P14: A proteção é contra acesso casual pela interface do app; não protege dados fora dela, o servidor, a web ou outros aparelhos, nem contra quem conhece o desbloqueio do aparelho ou controla um aparelho comprometido. Motivo e detalhes: `sabatina.md`, P14.
- P15: Todo o trabalho fica no repositório `app`; `home-lab` não recebe mudanças. Motivo e detalhes: `sabatina.md`, P15.

## Não verificado

- Nada registrado ainda.
