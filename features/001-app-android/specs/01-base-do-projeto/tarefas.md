# Tarefas da spec 01: base do projeto

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

## Preparação

- [x] T01 (R5) `Containerfile` com JDK 21, command-line tools, platform 37.2, build-tools 37.0.0 e licenças — `Containerfile`
- [x] T02 (R4, A2) Script que constrói a imagem se faltar e roda o Gradle no container — `scripts/gradle.sh`
- [x] T03 (R1) Wrapper do Gradle 9.9.4 com checksum — `gradlew`, `gradle/wrapper/`

## Comportamento: app abre a tela do Caderno

- [x] T04 (R1, R2) Teste: o nome do app e o `applicationId` esperados — `app/src/test/java/io/github/ton06/caderno/AppInfoTest.kt`
- [x] T05 (R1, R2) Implementação: projeto Gradle, manifesto, `MainActivity`, tema e tela inicial — `settings.gradle.kts`, `app/`
- [x] T06 (R3) Ícone adaptativo a partir do `icon.svg` da PWA — `app/src/main/res/`
- [x] T07 (A1) Rodar `testDebugUnitTest lintDebug assembleDebug` pelo script e conferir o APK

## Comportamento: fumaça somente leitura

- [x] T08 (R8, A5, A6) Teste: o script de fumaça aceita a versão certa, recusa a errada, exige `/backgrounds` e só usa GET — `scripts/test-fumaca.sh`
- [x] T09 (R8, R9) Implementação do script de fumaça — `scripts/fumaca.sh`

## CI

- [x] T10 (R6, R7, R8, R9, A3, A4, A5) Workflow com os jobs de imagem, build e fumaça — `.github/workflows/ci.yml`
- [x] T11 (R10, A7) Assistente para o console do Tailscale e as variáveis do repositório — `scripts/assistente-tailscale.sh`

## Fechamento

- [x] T12 README com como compilar e como configurar a fumaça — `README.md`
- [x] T13 Rodar a suíte completa, `bash -n` e `shellcheck` nos scripts, e os portões da constituição

## Revisão 2026-12-22

Veredito: precisa de ajustes (três apontamentos do eixo de padrões). No eixo da spec, R6, R7, R8 (no CI) e R10 só podem ser comprovados depois do primeiro push e da execução do assistente.

- [x] T14 (constituição, princípio 5; lint `DataExtractionRules`) Regras de extração de dados que excluem tudo do backup e da transferência entre aparelhos — `app/src/main/res/xml/data_extraction_rules.xml`, `AndroidManifest.xml`
- [x] T15 (lint `NotShrinkingResources`) `isShrinkResources = true` no build de release — `app/build.gradle.kts`
- [x] T16 (padrões) Passar o `GITHUB_TOKEN` ao `docker login` por variável de ambiente, não interpolado no script — `.github/workflows/ci.yml`
- [x] T17 (R6, R7, A3, A4) Conferir o primeiro run do CI na branch da spec: build verde com os artefatos `apk-debug` e `relatorios`, depois de duas correções no modo docker do `scripts/gradle.sh` (pasta de cache e HOME). A4 (publicar a imagem) e A6 (fumaça) só podem ser conferidos depois do merge na `main` e da execução do assistente.
- [x] T18 (R7, A4) Push para a `main` depois do merge do PR #1 publicou a imagem de build no GitHub Container Registry. A6 (fumaça) segue pendente até a execução do assistente.
