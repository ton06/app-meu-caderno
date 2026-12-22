# Tarefas da spec 02: notas no aparelho

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

## Preparação

- [x] T01 (R1) Dependências: Room, KSP, Lifecycle, coroutines, Robolectric — `gradle/libs.versions.toml`, `app/build.gradle.kts`

## Regras puras

- [x] T02 [P] (R6, A5) Teste e implementação do Markdown — `dominio/Markdown.kt`
- [x] T03 [P] (R7) Teste e implementação das tags — `dominio/Tags.kt`
- [x] T04 [P] (R7) Teste e implementação das datas — `dominio/Datas.kt`
- [x] T05 [P] (R2, R3, A2, A3) Teste e implementação da ordem, filtro e busca — `dominio/Lista.kt`

## Banco

- [x] T06 (R1, R4, A1, A6) Teste do repositório (criar, editar, fixar, excluir, vazio) com Robolectric — `dados/RepositorioDeNotasTest.kt`
- [x] T07 (R1, R4) Entidade, DAO, banco e repositório — `dados/`

## Tela

- [x] T08 (R8, R9) ViewModel e tela única com editor recolhido — `ui/`
- [x] T09 (R5, A4) Confirmação de exclusão — `ui/TelaNotas.kt`
- [x] T10 (A1, A4) Teste da tela com Robolectric e Compose — `ui/TelaNotasTest.kt`
- [x] T11 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: precisa de ajustes (dois apontamentos). Eixo da spec: R1 a R9 e A1 a A6 cobertos por testes (regras, banco e tela).

- [x] T12 (R4, princípio 1) Toque duplo em Guardar criava duas notas; o ViewModel ignora o segundo toque enquanto grava — `ui/NotasViewModel.kt`, `ui/TelaNotasTest.kt`
- [x] T13 (lint `UnusedResources`) Remover o texto da tela inicial antiga — `res/values/strings.xml`
