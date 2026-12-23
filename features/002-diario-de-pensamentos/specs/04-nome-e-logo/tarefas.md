# Tarefas da spec 04: nome e logo

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

- [x] T01 (R1, R2, R3, R5, A1, A2, A3, A5) Teste: nomes, frase da lista vazia e identificação — `AppInfoTest.kt`, `ui/TelaNotasTest.kt`
- [x] T02 (R1, R2, R3) Implementação — `res/values/strings.xml`, `AndroidManifest.xml`, `AppInfo.kt`, `ui/`, `dominio/Gamificacao.kt`
- [x] T03 (R1) Título das versões e README — `.github/workflows/publicar.yml`, `README.md`
- [x] T04 (R4) Três esboços da logo e escolha do dono
- [x] T05 (R4, A4) Ícone colorido e de uma cor — `res/drawable/`, `res/mipmap-anydpi/`
- [x] T06 (R4, A4) Conferir o ícone em imagem nos formatos do Android
- [x] T07 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta.

Eixo da spec, com os testes que comprovam cada item:
- R1, A1: `escreverGuardarEExcluir` confere o topo; o título das versões foi ensaiado com um `gh` falso.
- R1, R2, A2: `nome completo no app e curto embaixo do icone`.
- R3, A3: `escreverGuardarEExcluir`.
- R4, A4: ícone desenhado em imagem no círculo, no quadrado arredondado e na gota, e o de uma cor no círculo.
- R5, A5: `applicationId e o combinado na spec 01`. O banco e as preferências não mudaram em nenhuma das quatro specs.

Eixo de padrões: sem apontamentos.

O build de release, com a minificação, foi gerado sem erro e sem assinatura.

Não executado: a instalação sobre a 0.1.0 num telefone, que exige o APK assinado. Conferir na próxima versão, antes de desinstalar qualquer coisa.
