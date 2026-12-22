# Tarefas da spec 09: publicação

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

- [x] T01 (R1, A1) Teste e script da versão; CI roda o teste — `scripts/test-versao.sh`, `scripts/versao.sh`, `.github/workflows/ci.yml`
- [x] T02 (R2) Versão por propriedade e assinatura pelo ambiente; repasse no container — `app/build.gradle.kts`, `scripts/gradle.sh`, `.gitignore`
- [x] T03 (A2) Conferir localmente com uma chave descartável: `assembleRelease` e `apksigner verify`
- [x] T04 (R3, R4, A3) Workflow de publicação — `.github/workflows/publicar.yml`
- [x] T05 (R5) Assistente de assinatura — `scripts/assistente-assinatura.sh`
- [x] T06 (R6) README: instalar, atualizar e publicar — `README.md`
- [x] T07 Rodar `testDebugUnitTest lintDebug assembleDebug` e os testes dos scripts

## Revisão 2026-12-22

Veredito: pronta, com um cenário conferido só por leitura.

Eixo da spec:
- R1 a R6 cobertos.
- A1: `test-versao.sh` passa nos 13 casos e entrou no CI.
- A2 foi conferido com uma chave descartável, apagada logo depois:
  - o `assembleRelease` gerou `app-release.apk` com `minify` e `shrinkResources`;
  - o `apksigner verify` aceitou a assinatura no esquema v2;
  - o `aapt2` mostrou `versionCode` 100 e `versionName` 0.1.0.
- A3 não foi executado, porque exigiria empurrar uma tag no repositório público. A etapa "chave de assinatura" falha antes de qualquer build quando falta um dos três segredos; o `actionlint` aceita o workflow.

Eixo de padrões:
- O assistente rodou de ponta a ponta com um `gh` falso. Dois defeitos achados nesse teste já estão corrigidos:
  - com `pipefail`, o `awk ... exit` cortava o pipe do `keytool` e encerrava o script;
  - o `podman run -i` consumia a entrada das perguntas.
- O `shellcheck` não aponta nada.
