# Tarefas da spec 02: rascunho do editor

- Plano: [plan.md](plan.md)

Formato: `- [x] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

Código em `app/src/main/java/io/github/ton06/caderno/`; testes em `app/src/test/java/io/github/ton06/caderno/`. Em `RascunhoTest`, "reabrir" é criar outro `NotasViewModel` sobre o mesmo banco.

## Banco

- [x] T01 (R14, A19) Teste: banco criado na versão 1, com o SQL de `1.json` e notas dentro, abre na versão 2 com as notas iguais e sem rascunho — `dados/MigracaoTest.kt`
- [x] T02 (R14) Implementação: entidade, consultas do rascunho, versão 2 e `AutoMigration`; versionar `2.json` — `dados/Rascunho.kt`, `dados/NotaDao.kt`, `dados/BancoCaderno.kt`, `app/schemas/`

## Guardar sem perder versão

- [x] T03 (R10) Mover a tag e o texto da cópia para o domínio, sem mudar comportamento; os testes de sincronização continuam passando — `dominio/Conflito.kt`, `sinc/Sincronizador.kt`, `sinc/Sincronizacao.kt`, imports em `sinc/*Test.kt`
- [x] T04 (R5, R7, R9, R10, A6, A13, A14, A15) Testes: criar e editar apagam só o rascunho do próprio espaço; transação que falha no meio (gatilho SQL que recusa apagar o rascunho) não deixa nota e mantém o rascunho; nota alterada gera cópia; versão igual não gera; nota ausente ou excluída vira nova; `rascunho` devolve a nota com a `base` ou avisa que ela sumiu; adaptar os testes atuais ao novo retorno de `editar` — `dados/RepositorioDeNotasTest.kt`
- [x] T05 (R5, R7, R9, R10) Implementação: transação de guardar, `rascunho`, `preservar`, `criar` e `editar` — `dados/NotaDao.kt`, `dados/RepositorioDeNotas.kt`
- [x] T06 (R4, A4) Teste: com rascunho num espaço de servidor, sincronizar não envia nada, pendentes fica em 0 e a lista não muda — `sinc/SincronizadorTest.kt`

## Preservar e restaurar

- [x] T07 (R1) Ajustar os testes de tela que usam o editor para esperar `restaurando` ficar falso — `ui/TelaNotasTest.kt`, `ui/BarraDeFormatacaoTest.kt`, `ui/TelaCalendarioTest.kt`, `ui/TelaPerfilTest.kt`, `ui/BotaoDaContaTest.kt`
- [x] T08 (R1, R2, R3, R11, A1, A2, A3, A16) Testes: `preservarAgora` e reabrir, com nota nova e existente; texto idêntico, cursor no fim, barra recolhida; gravação sem sair do app em até 1 s; editor sem mudança não volta — `ui/RascunhoTest.kt`
- [x] T09 (R1, R2, R3, R11) Implementação: `espaco`, `restaurando` e `guardando` no estado, restauração, gravação com espera de 500 ms e `preservarAgora`, conforme D4 a D7 e D9 — `ui/NotasViewModel.kt`
- [x] T10 (R12, A17) Teste: `abrirEditor` chamado logo após criar o ViewModel mostra a pergunta de descarte e mantém o rascunho — `ui/RascunhoTest.kt`
- [x] T11 (R12) Implementação: `abrirEditor` espera a restauração — `ui/NotasViewModel.kt`

## Guardar e descartar pelo editor

- [x] T12 (R5, R6, R9, R10, A5, A7, A8, A9, A12, A13, A14) Testes: guardar e reabrir deixa uma nota só; `preservarAgora` antes da transação de guardar, ou depois de ela falhar, grava o rascunho, e depois de ela terminar não o recria; cancelar, descartar e excluir a nota em edição não deixam rascunho; avisos de nota excluída, ao restaurar e ao guardar, e de cópia — `ui/RascunhoTest.kt`
- [x] T13 (R5, R6, R9, R10) Implementação: `guardar` passa a `base` e traduz `Edicao` em aviso; aviso ao restaurar sem a nota original — `ui/NotasViewModel.kt`

## Troca de espaço

- [x] T14 (R7, R8, R9, A10, A11, A20) Testes: trocar fecha o editor, avisa e preserva; voltar restaura; guardar em cada espaço grava só nele; trocar durante guardar não fecha o editor do espaço novo; mover as notas do aparelho não leva o rascunho — `ui/RascunhoTest.kt`
- [x] T15 (R7, R8) Implementação: troca de espaço conforme D10 — `ui/NotasViewModel.kt`

## Falha ao gravar

- [x] T16 (R13, A18) Teste: com um gatilho SQL que recusa a gravação, o texto fica no editor e o aviso sai uma vez; sem o gatilho, a mudança seguinte é preservada — `ui/RascunhoTest.kt`
- [x] T17 (R13) Implementação: tratar `android.database.SQLException` na gravação do rascunho — `ui/NotasViewModel.kt`

## Saída de primeiro plano

- [x] T18 (R1, R2, A1, A2) Teste: com texto no editor, levar a Activity a `CREATED` deixa o rascunho no banco assim que o `onStop` retorna — `MainActivityTest.kt`
- [x] T19 (R1) Implementação: `onStop` espera `preservarAgora`, com teto de 2 s — `MainActivity.kt`

## Fechamento

- [x] T20 (R1, R2, R3, A1, A2, A3) Parte em aparelho real: escrever sem guardar, encerrar tirando o app dos recentes, reabrir e encontrar o texto — teste do usuário na 0.3.0, com o bloqueio ligado: reabriu bloqueado e achou o texto depois de desbloquear; modelo e versão do Android não informados
- [ ] T20 (R1, R2, R3, A1, A2, A3) Parte pendente: sair sem encerrar, encerrar pela tecla Voltar e repetir com 20 mil caracteres — não testado; conferência opcional que não impediu a publicação
- [x] T21 Rodar `scripts/gradle.sh testDebugUnitTest lintDebug assembleDebug` e conferir os portões de qualidade da constituição
