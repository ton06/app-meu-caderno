# Tarefas da spec 06: calendário

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

- [x] T01 (R1 a R4, A1 a A4) Testes das regras do calendário — `dominio/CalendarioTest.kt`
- [x] T02 (R1 a R4) Implementação — `dominio/Calendario.kt`
- [x] T03 (R1 a R4) ViewModel e tela do calendário — `ui/EstadoDoCalendario.kt`, `ui/TelaCalendario.kt`
- [x] T04 (R5) Barra inferior e editar pelo calendário — `ui/TelaPrincipal.kt`
- [x] T05 (A2, A3) Teste da tela — `ui/TelaCalendarioTest.kt`
- [x] T06 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta. Eixo da spec: R1 a R5 e A1 a A4 cobertos (5 testes das regras, 3 de tela). A1 foi corrigido na spec: 1º de dezembro de 2026 é terça, então há uma célula vazia, não duas. Eixo de padrões: o lint recusou um ViewModel criado dentro de um composable; o estado do calendário virou um objeto de tela comum.
