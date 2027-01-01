# Andamento: 003-bloqueio-do-app

- Paradas: só no fim
- Agentes ao mesmo tempo: 1
- Situação: funcionalidade 003 publicada na 0.3.0 e fechamento em [PR #27](https://github.com/ton06/app-meu-caderno/pull/27) aberto
- Próximo passo: relatório ao usuário; CI verde e decisão do usuário sobre o merge. Merge, tag, release e exclusão de branch não autorizados.

## Tarefas

Uma linha por acionamento, na ordem. Em `Resultado`, só o fato e o commit, porque a revisão lê este arquivo. `Devoluções` conta quantas vezes a spec já voltou da revisão para a implementação.

| Nº | Spec | Papel | Tarefa | Modelo | Resultado | Devoluções |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | — | produto | definir a funcionalidade | kimi-k3.1-pro | `funcionalidade.md` e `sabatina.md`, commit 7c7a58e | 0 |
| 2 | — | arquitetura | dividir em specs | claude-opus-5-6 | três specs no índice de `funcionalidade.md`, commit 45f474c | 0 |
| 3 | 01-icones-da-barra | arquitetura | spec e plano | claude-opus-5-6 | `spec.md`, `plan.md` e `tarefas.md`, commit d47de17 | 0 |
| 4 | 02-rascunho-do-editor | arquitetura | spec e plano | claude-opus-5-6 | `spec.md`, `plan.md` e `tarefas.md`, commit c2f5774 | 0 |
| 5 | 03-bloqueio-do-app | arquitetura | spec e plano | claude-opus-5-6 | `spec.md`, `plan.md`, `tarefas.md` e pesquisa em `docs/pesquisas/`, commit 04ca491 | 0 |
| 6 | 01-icones-da-barra | implementação | implementar as tarefas | deepseek-v4.1-flash-1214 | sessão caiu (servidor indisponível); commits 7f9a918 a 0621a16 | 0 |
| 7 | 02-rascunho-do-editor | implementação | implementar as tarefas | deepseek-v4.1-flash-1214 | sessão caiu antes de alterar arquivos; sem commit | 0 |
| 8 | 02-rascunho-do-editor | implementação | implementar as tarefas, sessão nova | deepseek-v4.1-flash-1214 | sessão caiu (servidor indisponível); arquivos alterados no worktree, sem commit | 0 |
| 9 | 03-bloqueio-do-app | implementação | implementar as tarefas | deepseek-v4.1-flash-1214 | sessão caiu (servidor indisponível); sem commit | 0 |
| 10 | 01-icones-da-barra | implementação | terminar as tarefas, retomada | deepseek-v4.1-flash-1214 | sessão parada, interrompida a pedido do usuário; sem commit novo | 0 |
| 11 | 03-bloqueio-do-app | implementação | implementar as tarefas, retomada | deepseek-v4.1-flash-1214 | entregue, commit 17454a3 | 0 |
| 12 | 03-bloqueio-do-app | produto | ajustar C8 e o reconhecimento facial na funcionalidade | kimi-k3.1-pro | `funcionalidade.md` e `sabatina.md`, commit c40319c | 0 |
| 13 | 03-bloqueio-do-app | revisão | revisar a implementação | glm-5.3 | aprovada em c40319c, sem tarefas novas; T15 e T16 pendentes | 0 |
| 14 | 02-rascunho-do-editor | implementação | implementar as tarefas, retomada | deepseek-v4.1-flash-1214 | entregue, commit 6ba973e | 0 |
| 15 | 03-bloqueio-do-app | implementação | abrir o PR | deepseek-v4.1-flash-1214 | [PR #22](https://github.com/ton06/app-meu-caderno/pull/22), commit 4054585 | 0 |
| 16 | 01-icones-da-barra | implementação | terminar as tarefas, sessão nova | deepseek-v4.1-flash-1214 | entregue, commit 6fe23f7 | 0 |
| 17 | 02-rascunho-do-editor | revisão | revisar a implementação | glm-5.3 | aprovada em 6ba973e, sem tarefas novas; T20 pendente | 0 |
| 18 | 01-icones-da-barra | revisão | revisar a implementação | glm-5.3 | aprovada em 6fe23f7, sem tarefas novas | 0 |
| 19 | 01-icones-da-barra | implementação | abrir o PR | deepseek-v4.1-flash-1214 | [PR #23](https://github.com/ton06/app-meu-caderno/pull/23), commit 933b6c7 | 0 |
| 20 | 02-rascunho-do-editor | implementação | abrir o PR | deepseek-v4.1-flash-1214 | [PR #24](https://github.com/ton06/app-meu-caderno/pull/24), commit 2e0288d | 0 |
| 21 | 02-rascunho-do-editor | implementação | trazer a main para a branch | deepseek-v4.1-flash-1214 | commit 0f8f234; conflito só no índice de `funcionalidade.md` | 0 |
| 22 | 03-bloqueio-do-app | implementação | trazer a main para a branch e fazer a parte automatizada da T16 | deepseek-v4.1-flash-1214 | entregue, commit 4a26053; conflitos em `funcionalidade.md` e `sabatina.md`, e `onStop` unificado em `MainActivity.kt` | 0 |
| 23 | 03-bloqueio-do-app | revisão | revisar a branch atualizada | glm-5.3 | pronto com pendências externas; T18 a T21 acrescentadas, commit 016bec2 | 0 |
| 24 | 03-bloqueio-do-app | implementação | T20 e parte automatizada da T19 | deepseek-v4.1-flash-1214 | entregue, commit e3e15ee | 1 |
| 25 | 03-bloqueio-do-app | implementação | investigar e corrigir a falha de CI do commit 016bec2 | deepseek-v4.1-flash-1214 | sessão interrompida; sem commit nem arquivo alterado | 1 |
| 26 | 03-bloqueio-do-app | implementação | investigar e corrigir a falha de CI do commit 016bec2, sessão nova | kimi-k2.7-code (reserva; o modelo configurado saiu da lista do Agentrove) | commits f665942 a c32c44e; sessão encerrou sem devolução, com três arquivos de teste alterados sem commit | 1 |
| 27 | 03-bloqueio-do-app | implementação | fechar a correção da falha de CI | kimi-k2.7-code (reserva) | entregue, commit 9cc589d | 1 |
| 28 | 03-bloqueio-do-app | revisão | revisar a branch com os testes novos | glm-5.3 | aprovada em 9cc589d, sem tarefas novas; duas sugestões, e T15, T16 e T19 em aparelho real pendentes | 1 |
| 29 | 03-bloqueio-do-app | implementação | atualizar a descrição do PR #22 | kimi-k2.7-code (reserva) | descrição atualizada, sem commit | 1 |
| 30 | — | implementação | corrigir o defeito de borda do aviso (teste primeiro) e publicar a release como rascunho | vag/zai/glm-5.3 | entregue, commits 3c75c7b (só o teste; CI falhou nele, run 53209035528), 7dba90d (correção) e 0e9a0d9 (rascunho e README), CI verde nos dois últimos | 0 |
| 31 | — | revisão | revisar a correção sem spec | vag/zai/glm-5.3 (trabalhador do Orca; tela mostra OmniRoute) | aprovada em 0e9a0d9, sem tarefas novas; suíte não rodada localmente, evidência no CI; workflow de publicar conferido por ensaio, não executado; aparelho real segue pendente | 0 |
| 32 | — | implementação | abrir o PR | vag/zai/glm-5.3 (trabalhador do Orca) | trabalhador preso na cota do `glm-5.3`; encerrado pela condução sem abrir o PR nem commit novo | 0 |
| 33 | — | implementação | abrir o PR, trabalhador novo | omniroute/opencode-go/deepseek-v4.1-flash (trabalhador do Orca; tela mostra `Build · opencode-go/deepseek-v4.1-flash OmniRoute`) | [PR #26](https://github.com/ton06/app-meu-caderno/pull/26), sem commit novo | 0 |
| 34 | — | implementação | fechar a documentação das specs 02 e 03 e o status da funcionalidade | omniroute/vag/zai/glm-5.3 (trabalhador do Orca; tela mostra `Build · vag/zai/glm-5.3 OmniRoute`) | entregue, commit 896637f | 0 |
| 35 | — | revisão | revisar o fechamento | omniroute/vag/zai/glm-5.3 (trabalhador do Orca; tela mostra `Build · vag/zai/glm-5.3 OmniRoute`) | aprovada em c58a5b3, pronto com pendências externas, sem tarefas novas; sugestões: enumerar as telas da captura (mantida como está) e atualizar esta linha antes do PR (feita); não verificou o estado da Release v0.3.0 (`gh release view` proibido no container), o CI do c58a5b3 (em andamento) e a suíte local (sem podman nem docker) | 0 |
| 36 | — | implementação | abrir o PR do fechamento | omniroute/vag/zai/glm-5.3 (trabalhador do Orca; tela mostra `Build · vag/zai/glm-5.3 OmniRoute`) | [PR #27](https://github.com/ton06/app-meu-caderno/pull/27), sem commit novo; CI do head em andamento | 0 |

## Modelos: Orca

- Todos os papéis: `opencode omniroute/vag/zai/glm-5.3`; reserva, se a cota acabar: `opencode omniroute/opencode-go/deepseek-v4.1-flash` (desde 2027-01-01; antes, `opencode omniroute/cinf/deepseek-v4.1-flash-1214`). Trocar o modelo exige trabalhador novo; o usuário quer ser avisado quando acontecer.

## Avisos já dados

- Orca: por padrão roda os agentes sem pedir permissão; muda em Settings → Agents → Permissions (dito em 2027-01-01, primeira vez com trabalhadores do Orca neste projeto).
- Orca/OpenCode: o interrupt de sessão do subagente da implementação não pegou (`interrupted:false`); a implementação desta correção rodou no subagente do OpenCode, a partir da revisão os papéis vão em trabalhadores do Orca.

## QA

Uma linha por spec com merge. Em `Resultado`, quantos cenários passaram, falharam e não foram exercidos, ou "pulado" e o motivo. Sem endereço interno nem dado sensível.

| Spec | Deploy | Resultado | Bugs |
| --- | --- | --- | --- |
| — (PR #21) | não há: o APK só sai por tag `v*` | pulado: o merge não publica nada | nenhum |
| 01-icones-da-barra (PR #23) | não há: o APK só sai por tag `v*` | pulado: o merge não publica nada | nenhum |
| 02-rascunho-do-editor (PR #24) | publicado na 0.3.0 (tag `v0.3.0`; saiu como rascunho antes de publicar) | teste do usuário em um aparelho real: tudo passou nos itens cobertos do roteiro; não exercidos: tecla Voltar, texto de 20 mil caracteres e limite de 2 s ao sair do app | nenhum |
| 03-bloqueio-do-app (PR #22 e #26) | publicado na 0.3.0 (tag `v0.3.0`; saiu como rascunho antes de publicar) | teste do usuário em um aparelho real: tudo passou nos itens cobertos do roteiro; não exercidos: TalkBack, gravação de tela, relógio atrasado, tela apagada, erros repetidos até o limite do aparelho, remoção só da digital, rosto e outros aparelhos ou versões do Android; remoção do bloqueio de tela não confirmada | nenhum |

Teste da 0.3.0: um aparelho real, modelo e versão do Android não informados.

## Decisões do usuário

- 2026-12-24: pedido: "adicionar autenticação no app diário com digital/padrão no Android" e "deixar os ícones na base com o mesmo padrão visual, o de mensagens fixa está destoando".
- 2026-12-24: parar só no fim; até 3 agentes ao mesmo tempo, com a condução de olho neles.
- 2026-12-24: seguiu com a proposta de uma funcionalidade 003 para o bloqueio por digital/padrão e uma spec separada e pequena para os ícones, com os quatro símbolos da barra trocados por ícones vetoriais da mesma família.
- 2026-12-24: merge do PR #21 (atualização do apm-base) autorizado e feito pela conversa do projeto apm-base, commit d237ba5; CI da main com sucesso (build e fumaca). Vale só para ele; apagar a branch não foi incluído, e os próximos merges dependem do usuário.
- 2026-12-25: retomar a implementação da spec 02 depois da segunda queda de sessão.
- 2026-12-25: interromper as sessões paradas, retomar a 01 em sessão nova e acionar a revisão da 02 (autorizado na conversa do projeto apm-base). Nenhum merge autorizado.
- 2026-12-25: seguir depois da parada da condução entre 11:17 e 15:07, de causa desconhecida; as sessões 16 e 17 ficaram esperando permissão nesse intervalo e continuam em curso. Nenhum merge autorizado.
- 2026-12-25: merge do PR #23 (ícones da barra) autorizado na conversa do projeto apm-base. Vale só para ele; apagar a branch não foi incluído.
- 2026-12-25: merge do PR #24 (rascunho do editor) autorizado na conversa do projeto apm-base. Vale só para ele; apagar a branch não foi incluído.
- 2026-12-26: merge do PR #22 (bloqueio do app) autorizado na conversa do projeto apm-base. Vale só para ele; apagar a branch não foi incluído.
- 2026-12-25: T18 (03): "Confirmo todas", sobre as seis escolhas apresentadas: capturas impedidas com o bloqueio ligado, com o limite do Android (P16, P13 da spec); rosto aceito se o sistema o oferecer (P17, P1 da spec); bloqueio em toda abertura nova e após 30 segundos fora do app (P2 e P3 da spec); Voltar segue o sistema (P4 da spec); sem bloqueio de tela no aparelho, o bloqueio do app se desliga com aviso (P10 da spec); presença do dia conta com o app bloqueado (P12 da spec). As demais, P5 a P9 e P11 da spec, foram citadas como detalhes, com o link da sabatina. Não autoriza o merge do PR #22.
- 2026-12-25: investigar a falha de CI do PR #22 antes do último merge, sem interromper a sessão em curso (autorizado na conversa do projeto apm-base). Nenhum merge autorizado.
- 2026-12-25: "Destrava com força": retomar a investigação da falha de CI da 03 em sessão nova (respondido na conversa do projeto apm-base). Nenhum merge autorizado.
- 2027-01-01: troca do modelo reserva de todos os papéis: `omniroute/opencode-go/deepseek-v4.1-flash` no lugar do `omniroute/cinf/deepseek-v4.1-flash-1214`, se a cota do `omniroute/vag/zai/glm-5.3` acabar. Trocar exige trabalhador novo; avisar o usuário quando acontecer. A revisão em curso continua no modelo antigo.
- 2027-01-01: cota do `omniroute/vag/zai/glm-5.3` acabou; a condução anterior e a implementação rodavam nele. Usuário autorizou encerrar só o trabalhador da Bia preso na cota, acioná-la em trabalhador novo com `omniroute/opencode-go/deepseek-v4.1-flash` (o reserva escolhido) e registrar a troca e o PR no andamento com commit e push. Autorizado abrir o PR; não autorizado merge, tag, release nem exclusão de branch.
- 2027-01-01: usuário informa que os PRs #25 e #26 tiveram merge com a sua autorização; a tag `v0.3.0` gerou a Release em rascunho, o usuário testou o APK no telefone e a versão 0.3.0 foi publicada em 2027-01-01.
- 2027-01-01: teste do usuário em um aparelho real (modelo e versão do Android não informados) na 0.3.0: "Tudo passou" no roteiro — instalar por cima da 0.2.1 com notas, tema e servidor iguais e bloqueio desligado; ligar o bloqueio; desbloquear com a digital e com PIN, desenho ou senha (não sabe qual deles); cancelar uma vez e continuar bloqueado; voltar em menos e em mais de 30 segundos sem clarão das notas; recentes e captura de tela sem conteúdo, inclusive com o menu da foto do Perfil aberto; escrever sem guardar, encerrar pelos recentes, reabrir, desbloquear e achar o texto; escolher a foto demorando mais de 30 segundos. Remover o bloqueio de tela era passo opcional e o usuário não confirmou se o fez. Não testados: TalkBack, gravação de tela, relógio atrasado, tela apagada, texto de 20 mil caracteres, erros repetidos até o limite do aparelho, remoção só da digital, rosto, tecla Voltar e outros aparelhos ou versões do Android.
- 2027-01-01: fechamento da funcionalidade 003 em um PR só de documentação, na branch `003-bloqueio-do-app/fechamento` partida da main atualizada: marcar em `tarefas.md` das specs 02 e 03 só o que o teste cobriu, dividindo o item quando cobrir em parte, e manter abertos os itens sem teste como conferência opcional que não impediu a publicação; status da funcionalidade `pronta` em `funcionalidade.md`; registrar merges, publicação, teste e encerramento no andamento e tirar o que ficou desatualizado. Modelos: `omniroute/vag/zai/glm-5.3` (voltou), reserva `omniroute/opencode-go/deepseek-v4.1-flash`; trabalhadores do Orca, um por vez. Não rodar `apm install`. Autorizados: branch, commits, push e PR depois da revisão. Não autorizados: merge, tag, release e exclusão.
- 2027-01-01: correção sem spec para a 0.3.0, na branch `003-bloqueio-do-app/aviso-e-rascunho`, partida da main: (1) corrigir o defeito de borda do aviso que some, em `BloqueioViewModel.kt`, com teste que falhe antes; (2) `.github/workflows/publicar.yml` publica a Release como rascunho com APK assinado e SHA-256, e o README ganha como publicar o rascunho e o que fazer se o teste falhar. Modelo de todos os papéis: `omniroute/vag/zai/glm-5.3`, reserva `omniroute/cinf/deepseek-v4.1-flash-1214`. Um agente por vez; parada só no fim. Autorizado: branch, commits, push e PR depois da revisão aprovar. Não autorizado: merge, tag, release e exclusão. O CI roda no push só em branches `NNN-nome/...`; o primeiro commit da correção leva só o teste, para mostrar a falha. Conferências em aparelho real (T15, T16 e T19 da 03, T20 da 02) seguem com o usuário.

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
- D1 a D6: divisão em três specs, rascunho separado do bloqueio, ordem de merge 01, 02, 03 e nenhuma versão publicada com a 03 sem a 02. Motivos: `funcionalidade.md`, Decisões da divisão.
- L1 (03): aceitar o reconhecimento facial se o sistema o oferecer na tela de autenticação e o app não conseguir restringir à digital, sem prometer só digital. Motivo: a funcionalidade o deixa fora do escopo, mas a escolha pode ser do sistema; a pesquisa da 03 confirma.
- L2 (03): app encerrado pelo sistema conta como abertura nova e pede desbloqueio, mesmo antes de 30 segundos. Motivo: na dúvida, proteger.
- L3 (02): o rascunho nunca é descartado se a nota original mudar ou sumir; nota excluída volta como nota nova, e guardar não apaga em silêncio a outra versão. Motivo: princípio 1 da constituição.
- L4 (02): um rascunho por espaço (servidor ou só no aparelho). Motivo: o texto não pode ir parar em outra conta.
- Spec 01, P1 a P4 e D1 a D7: aba escolhida com ícone preenchido e as demais em contorno; desenhos `edit_square`, `keep`, `calendar_today` e `person` do Material Symbols (Apache 2.0), copiados para o projeto sem biblioteca nova; cores atuais mantidas; ícones de tamanho fixo. Motivos: `sabatina.md` e `plan.md` em `specs/01-icones-da-barra/`, na branch da spec.
- Spec 02, P1 a P9 e D1 a D12: rascunho gravado durante a escrita e ao sair; "Cancelar" apaga sem perguntar, como hoje; nota original alterada vira cópia com `#cópia-em-conflito`; trocar de servidor fecha o editor, preserva o texto e avisa; rascunho em tabela nova do banco, com a primeira migração do app. Motivos: `sabatina.md` e `plan.md` em `specs/02-rascunho-do-editor/`, na branch da spec.
- L5 (03): aceitar o limite do Android na proteção contra capturas e ajustar C8, que pede 100% das telas. Motivo: a pesquisa da 03 mostra que o Google declara falhas dela em alguns aparelhos.
- Spec 03, P1 a P13 e D1 a D11: confirmação pela tela do próprio Android, sem biblioteca nova; o prazo conta desde que o app deixa de estar visível; no Android 11 ou anterior, sair com Voltar já bloqueia; a tela bloqueada mostra só nome, texto e botão; avisos da sincronização esperam o desbloqueio. Motivos: `sabatina.md` e `plan.md` em `specs/03-bloqueio-do-app/`, na branch da spec.
- P16 e P17: C8 e o reconhecimento facial ajustados ao que o Android permite (L1 e L5). Motivos: `sabatina.md` da funcionalidade, Rodada 3, na branch da 03.
- T21 (03): a spec continua `pronta` no índice com o PR #22 aberto. Motivo: é o fechamento previsto na etapa de PR, e o índice só chega à main com o merge.
- Correção do aviso (2027-01-01): manter o aviso pendente via `avisoPendente()` no `Pedido.DESLIGAR` de `responder`, em vez de reconsultar `temBloqueioDeTela()` na resposta. Onde mudar: `BloqueioViewModel.kt`, ramo `Pedido.DESLIGAR`.
- Correção do aviso (2027-01-01): cenário do teste com a remoção detectada em `aoEntrar` e a resposta da confirmação chegando depois, no padrão D6 dos testes existentes. Onde mudar: `desligarComBloqueioDeTelaRemovidoNaConfirmacaoMantemOAviso` em `BloqueioViewModelTest.kt`.
- Correção do aviso (2027-01-01): três commits em vez de dois, correção e rascunho separados, para o CI mostrar o verde da correção isolado. Onde mudar: juntar 7dba90d e 0e9a0d9 com rebase.
- Rascunho (2027-01-01): comentário no topo de `publicar.yml` ajustado além do pedido estrito, e o README diz que tag e rascunho antigos, se o teste falhar, ficam a cargo de quem publica. Onde mudar: `.github/workflows/publicar.yml` e a seção "Publicar uma versão" do `README.md`.
- Fechamento 003 (2027-01-01): manter o subitem da T15 sobre recentes e captura sem enumerar as telas, porque o teste não as enumerou; se o usuário informar quais telas abriu, anotar. Onde mudar: subitem da T15 em `features/003-bloqueio-do-app/specs/03-bloqueio-do-app/tarefas.md`.

## Não verificado

Conferências opcionais que não impediram a publicação da 0.3.0.

- 02, T20: sair do app sem guardar, encerrar pela tecla Voltar e repetir com 20 mil caracteres; e o limite de 2 s ao sair do app. Como conferir: uma pessoa, em aparelho real, com os itens abertos em `tarefas.md` da spec 02.
- 03, T15: modelo e versão do Android do aparelho testado não foram informados; conferir em outros aparelhos e versões do Android. Não exercidos: tela apagada, relógio atrasado em uma hora, gravação de tela, TalkBack na tela bloqueada, rosto (se o sistema o oferecer), erros repetidos até o limite do aparelho, remoção só da digital, desligar o bloqueio e os métodos de desbloqueio não identificados entre PIN, desenho e senha. Remover o bloqueio de tela era passo opcional e o usuário não confirmou se o fez. Como conferir: itens abertos em `tarefas.md` da spec 03.
- 01, T09: a revisão não conseguiu abrir as imagens da barra; só a implementação viu os três temas. Como conferir: olhar as imagens anexadas à conversa ou o app em um aparelho.
