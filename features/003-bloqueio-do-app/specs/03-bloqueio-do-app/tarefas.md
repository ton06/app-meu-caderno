# Tarefas da spec 03: bloqueio do app

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

Caminhos de código a partir de `app/src/main/java/io/github/ton06/caderno/`; de teste, a partir de `app/src/test/java/io/github/ton06/caderno/`.

## Preparação

- [x] T01 (R1, R16) Preferência com `ligado` e `desativacaoPorAvisar`, ambos falsos por padrão — `dados/PreferenciaDeBloqueio.kt`, `CadernoApp.kt`

## Regras do bloqueio

De T02 a T05, escreva um caso, veja falhar e faça em T06 o mínimo para ele passar, antes do próximo.

- [x] T02 (R1, R3, R4, R5, A2, A3, A4, A5) Teste: vem desligado; ligar e desligar só com resposta positiva; cancelar não muda nada; resposta sem pedido é ignorada; uma confirmação não serve duas vezes; sem bloqueio de tela não liga, nem se ele sumir durante a confirmação — `ui/BloqueioViewModelTest.kt`
- [x] T03 (R6, R7, R8, A6, A7, A8, A9, A10) Teste, com relógio falso: ViewModel novo começa bloqueado; 29.999 ms não bloqueia e 30.000 ms bloqueia; com o relógio padrão, mudar a data do sistema não altera o prazo; confirmação demorada e bem-sucedida deixa o app aberto — `ui/BloqueioViewModelTest.kt`
- [x] T04 (R10, R11, A14) Teste: oferece uma vez por bloqueio; cancelar várias vezes mantém bloqueado e aceita novo pedido — `ui/BloqueioViewModelTest.kt`
- [x] T05 (R15, R16, A19, A20, A21) Teste: com bloqueio de tela, continua ligado; sem ele, desliga e avisa na criação, na volta e ao tocar em "Desbloquear"; o aviso reaparece em um ViewModel novo até ser fechado — `ui/BloqueioViewModelTest.kt`
- [x] T06 (R1, R3, R4, R5, R6, R7, R8, R10, R11, R15, R16) Implementação — `ui/BloqueioViewModel.kt`

## Tela bloqueada

- [x] T07 (R9, R13, A12, A13, A17) Teste: bloqueado, só existem o nome, o texto e o botão; Ctrl+N e `/` não agem; o diálogo de exclusão some sem excluir; desbloqueado, voltam a mesma aba, o mês do calendário e o texto do editor; os dois avisos aparecem e fecham — `ui/TelaBloqueadaTest.kt`
- [x] T08 (R5, R9, R10, R13, R16) Implementação: `ComBloqueio`, tela bloqueada e avisos — `ui/TelaBloqueada.kt`

## Ligação com o Android

- [x] T09 (R3, R6, R7, R10, R11, R12, R14, R17, R18, A6, A11, A14, A15, A16, A18, A22, A23) Teste, com `ShadowKeyguardManager` e `receiveResult`: abre bloqueada e pede a confirmação uma vez; resposta positiva desbloqueia; recriar a tela não bloqueia nem pede de novo; Voltar sai do app; `FLAG_SECURE` acompanha a opção, inclusive em um diálogo; a foto escolhida após 30 segundos é usada — `BloqueioNaActivityTest.kt`
- [x] T10 (R3, R6, R7, R8, R10, R12, R13, R14, R17, R18) Implementação: ViewModel, `registerForActivityResult`, `onStart`, `onStop` com `aoSair()` primeiro, `FLAG_SECURE` antes do `setContent`, `EstadoDoCalendario` fora do bloqueio — `MainActivity.kt`

## Opção no Perfil

- [x] T11 (R2, A2) Teste: a opção mostra o estado e os textos, tem nome acessível, e tocar pede a mudança sem trocar o estado sozinha; sem o parâmetro, não aparece — `ui/TelaPerfilTest.kt`
- [x] T12 (R2) Implementação — `ui/TelaPerfil.kt`, `ui/TelaPrincipal.kt`, `MainActivity.kt`

## Sincronização

- [x] T13 [P] (R19, R20, A24, A25) Teste: com o bloqueio ligado na preferência, a sincronização atualiza as notas; um aviso emitido sem ninguém ouvindo chega a quem ouvir depois, uma única vez — `sinc/AvisosDaSincronizacaoTest.kt`
- [x] T14 (R20) Implementação, depois de T13: canal no lugar do `MutableSharedFlow` — `sinc/Sincronizacao.kt`

## Conferência em aparelho e com a spec 02

- [ ] T15 **Pessoa, em aparelho real.** Anotar modelo e versão do Android — teste do usuário na 0.3.0 em um aparelho real; modelo e versão do Android não informados. O ideal é um com Android 8 ou 9, um com 10 e um com 12 ou mais novo, sendo um deles de fabricante que altere o sistema:
  - [x] atualizar por cima da versão publicada: notas, tema e servidor iguais, bloqueio desligado (A1) — da 0.2.1 para a 0.3.0
  - [x] parte: ligar e desbloquear com a digital, e desbloquear uma vez com PIN, desenho ou senha (A2, A3, A16) — o método não foi identificado entre PIN, desenho e senha
  - [ ] parte: desligar o bloqueio e desbloquear com cada método separadamente (A2, A3, A16) — não testado; conferência opcional que não impediu a publicação
  - [x] parte: cancelar uma vez e continuar bloqueado (A4, A14)
  - [ ] parte: errar várias vezes, até o limite do próprio aparelho, e ainda conseguir entrar (A4, A14) — não testado; conferência opcional que não impediu a publicação
  - [x] parte: voltar em menos e em mais de 30 segundos (A8, A9, A10)
  - [ ] parte: voltar com a tela apagada e com o relógio atrasado em uma hora (A8, A9, A10) — não testado; conferência opcional que não impediu a publicação
  - [x] parte: ao voltar bloqueado, nenhum clarão do conteúdo (A6, A9) — ao voltar em menos e em mais de 30 segundos
  - [ ] parte: filmar com outro aparelho (A6, A9) — não testado; conferência opcional que não impediu a publicação
  - [x] parte: recentes e captura sem conteúdo, inclusive com o menu da foto do Perfil aberto (A22, A23)
  - [ ] parte: gravação sem conteúdo, nas telas lista, editor, Perfil e diálogo, e durante o gesto de abrir os recentes (A22, A23) — não testado; conferência opcional que não impediu a publicação
  - [ ] remover a digital; depois remover todo bloqueio de tela, com o app fechado e com ele já bloqueado (A19, A20, A21) — passo opcional do roteiro do teste; o usuário não confirmou se o fez. Conferência opcional que não impediu a publicação
  - [x] escolher uma foto demorando mais de 30 segundos (A18)
  - [ ] TalkBack na tela bloqueada não lê nada do diário (R9) — não testado; conferência opcional que não impediu a publicação
  - [ ] se houver rosto cadastrado, anotar se o sistema o oferece (P1) — não testado; conferência opcional que não impediu a publicação
- [x] T16 (R9, R13, A26) Com a spec 02 na `main`, parte automatizada: com o bloqueio ligado e texto no editor, encerrar a Activity, reabrir com ViewModels novos sobre o mesmo banco, confirmar que nem o rascunho nem o aviso de nota original excluída aparecem, desbloquear e encontrar o texto no editor e o aviso — `BloqueioNaActivityTest.kt`
- [x] T16 (R9, R13, A26) Parte em aparelho real: escrever, encerrar o app, reabrir, desbloquear e encontrar o rascunho, que não aparece antes — teste do usuário na 0.3.0: escreveu sem guardar, encerrou pelos recentes, reabriu bloqueado, desbloqueou e encontrou o texto

## Fechamento

- [x] T17 Rodar a suíte completa e os portões da constituição: `scripts/gradle.sh testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-25

Revisão de `origin/main...HEAD` (4a26053), eixos spec e padrões. Veredito: **pronto com pendências externas** (aparelho real). Nada que bloqueie o merge.

- [x] T18 Confirmar com o usuário as decisões assumidas da sabatina da funcionalidade (P16 e P17, rodada 3) e da spec (P1 a P13), registradas na mesma branch sem resposta dele. Se discordar, rever C8, R17 e os textos. — confirmada pelo usuário em 2026-12-25; veja Decisões do usuário em andamento.md
- [x] T19 (R17, C8, A22) Parte em aparelho real: verificar a proteção de recentes/captura também no menu suspenso de foto do Perfil (`TelaPerfil.kt:223`), porque o plano pediu todas as telas, diálogos e menus — teste do usuário na 0.3.0: recentes e captura sem conteúdo com o menu da foto do Perfil aberto
- [x] T19 (R17, C8, A22) Parte automatizada: a janela do menu suspenso da foto, no Perfil, recebe `FLAG_SECURE` com o bloqueio ligado e não recebe com ele desligado; a janela é lida da lista do `WindowManager` e os parâmetros pela `getParams$androidx_compose_ui_ui` do `PopupLayout`, por reflexão — `BloqueioNaActivityTest.kt`
- [x] T20 (R9, A12) Teste: o atalho `/` não age com o app bloqueado (a busca não existe), e o mesmo toque foca a busca com o app desbloqueado — `ui/TelaBloqueadaTest.kt`
- [x] T21 Levar à condução: a spec 03 foi marcada `pronta` no índice de `funcionalidade.md` com o PR #22 ainda aberto; a condução decidiu manter `pronta`, porque o PR fecha o índice no merge.
- [x] T22 Investigar e corrigir a falha intermitente de `TelaPerfilTest.opcaoDeBloqueioMostraEstadoETextosEPedeMudanca` no CI do commit 016bec2 (run 51853230338). Causa: o teste clicava em "Perfil" e conferia a opção sem esperar `TelaPerfil` carregar as notas; quando `vm.todas` ainda não tinha emitido, a tela retornava vazia (`val notas = carregadas ?: return`) e o assert `assertIsDisplayed` falhava com a mesma mensagem do CI. Mecanismo demonstrado fora da branch: sem espera reproduz a mensagem do CI; com espera pelo texto "Só no aparelho" na semântica passa. O mecanismo reproduz a falha, mas não prova que foi exatamente ele na execução 51853230338. Correção: após clicar em "Perfil", esperar até "Só no aparelho" existir na semântica. Texto aplicado nos três arquivos que navegam para o Perfil: `BloqueioNaActivityTest.kt`, `ui/BarraInferiorTest.kt` e `ui/TelaPerfilTest.kt`. Contagens: antes, 148 execuções sem atraso (40 com carga) não falharam; depois, 10 execuções com carga das três classes e 2 execuções com carga da suíte inteira passaram. — `BloqueioNaActivityTest.kt`, `ui/BarraInferiorTest.kt`, `ui/TelaPerfilTest.kt`

Testes no CI do commit 4a26053 (`testDebugUnitTest lintDebug assembleDebug`): 49 tarefas executadas, BUILD SUCCESSFUL, zero falhas — BloqueioNaActivityTest 9/9, BloqueioViewModelTest 26/26, TelaBloqueadaTest 6/6, AvisosDaSincronizacaoTest 2/2, TelaPerfilTest 6/6. Sem container de build no ambiente local (sem podman e sem daemon Docker); suíte rodada pelo CI do GitHub, não localmente.
