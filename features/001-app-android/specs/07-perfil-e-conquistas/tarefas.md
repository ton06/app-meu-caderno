# Tarefas da spec 07: perfil e conquistas

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

- [x] T01 (R1 a R4, A1, A2) Porta dos testes da web — `dominio/GamificacaoTest.kt`
- [x] T02 (R1 a R4) Porta da lógica — `dominio/Gamificacao.kt`
- [x] T03 (R3) Presença nas preferências e registro no `onStart` — `dados/PresencaNoAparelho.kt`, `MainActivity.kt`
- [x] T04 (R4, R5) Tela do perfil e terceira aba — `ui/TelaPerfil.kt`, `ui/TelaPrincipal.kt`
- [x] T05 (A2, A3) Teste da tela — `ui/TelaPerfilTest.kt`
- [x] T06 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta, depois de um ajuste. Eixo da spec: R1 a R5 e A1 a A3 cobertos. Os 11 casos da web foram portados, mais um que confere as 12 conquistas, e há 2 testes de tela.

Ajuste: o teste de tela de A3 achou um defeito. Na primeira abertura, o perfil era calculado com a lista ainda vazia, gravava "nenhuma vista" e, quando as notas chegavam, anunciava "Primeira página" como nova. Agora o perfil espera o banco responder (`todas` começa em `null`).
