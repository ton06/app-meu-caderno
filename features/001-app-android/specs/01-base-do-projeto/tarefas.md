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
- [ ] T13 Rodar a suíte completa, `bash -n` e `shellcheck` nos scripts, e os portões da constituição
