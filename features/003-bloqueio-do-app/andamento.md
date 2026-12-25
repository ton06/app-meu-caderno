# Andamento: 003-bloqueio-do-app

- Paradas: só no fim
- Agentes ao mesmo tempo: 3
- Situação: em andamento
- Próximo passo: produto define a funcionalidade; depois, arquitetura divide em specs

## Tarefas

Uma linha por acionamento, na ordem. Em `Resultado`, só o fato e o commit, porque a revisão lê este arquivo. `Devoluções` conta quantas vezes a spec já voltou da revisão para a implementação.

| Nº | Spec | Papel | Tarefa | Modelo | Resultado | Devoluções |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | — | produto | definir a funcionalidade | kimi-k3.1-pro | em curso | 0 |

## QA

Uma linha por spec com merge. Em `Resultado`, quantos cenários passaram, falharam e não foram exercidos, ou "pulado" e o motivo. Sem endereço interno nem dado sensível.

| Spec | Deploy | Resultado | Bugs |
| --- | --- | --- | --- |
| — (PR #21) | não há: o APK só sai por tag `v*` | pulado: o merge não publica nada | nenhum |

## Decisões do usuário

- 2026-12-24: pedido: "adicionar autenticação no app diário com digital/padrão no Android" e "deixar os ícones na base com o mesmo padrão visual, o de mensagens fixa está destoando".
- 2026-12-24: parar só no fim; até 3 agentes ao mesmo tempo, com a condução de olho neles.
- 2026-12-24: seguiu com a proposta de uma funcionalidade 003 para o bloqueio por digital/padrão e uma spec separada e pequena para os ícones, com os quatro símbolos da barra trocados por ícones vetoriais da mesma família.
- 2026-12-24: merge do PR #21 (atualização do apm-base) autorizado. Vale só para ele; apagar a branch não foi incluído.

## Assumidas

Recomendações do time adotadas sem resposta do usuário.

- Nome da funcionalidade: `003-bloqueio-do-app`. Motivo: descreve a capacidade principal; onde está: nome da pasta e da branch.

## Não verificado

- Nada registrado ainda.
