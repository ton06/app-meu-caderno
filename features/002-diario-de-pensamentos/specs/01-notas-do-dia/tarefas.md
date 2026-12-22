# Tarefas da spec 01: notas do dia

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

- [x] T01 (R4, A3) Teste: data e hora de criação completas — `dominio/DatasTest.kt`, `ui/TelaNotasTest.kt`
- [x] T02 (R4) Implementação — `dominio/Datas.kt`, `ui/CartaoNota.kt`
- [x] T03 (R1, R2, R3, A1, A2) Teste: + abre o editor visível, some e volta — `ui/TelaNotasTest.kt`
- [x] T04 (R1, R2, R3) Implementação — `ui/TelaPrincipal.kt`, `ui/TelaNotas.kt`, `ui/Editor.kt`
- [x] T05 (R5, R6, R7, R8, A4, A5, A6, A7) Teste: aba Fixadas — `ui/TelaNotasTest.kt`, `dominio/ListaTest.kt`
- [x] T06 (R5, R6, R7, R8) Implementação e saída do `Filtro` — `dominio/`, `ui/`
- [x] T07 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta.

Eixo da spec, com os testes que comprovam cada item:
- R1, R3, A1: `maisSomeComOEditorAbertoEVoltaAoCancelar`; nas Fixadas, `abaFixadasMostraSoAsFixadasComBusca`.
- R2, A2: `maisMostraOEditorComAListaRolada`, com 30 notas e a lista no fim; confere também o foco.
- R4, A3: `dataEHoraSempreCompletas` e `cartaoMostraACriacaoMesmoDepoisDeEditar`.
- R5, R6, R8, A4, A5, A7: `abaFixadasMostraSoAsFixadasComBusca` e `abaFixadasVazia`.
- R7, A6: `editarPelasFixadasAbreOEditorEmNotas`.

Eixo de padrões:
- Notas e Fixadas usam a mesma tela; cada aba tem a sua própria rolagem.
- O `Filtro` saiu do domínio e do ViewModel, sem sobra.

Não executado: a tela num telefone de verdade.
