# Tarefas da spec 08: aparência

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

- [x] T01 (R3, R5, R6, A3, A4) Testes e cliente da galeria — `rede/ClienteFundosTest.kt`, `rede/ClienteFundos.kt`
- [x] T02 (R1, R2, R4) Testes e implementação das preferências e do cache — `dados/AparenciaTest.kt`, `dados/`
- [x] T03 (R3, R4, A2) Testes e ViewModel da aparência (aplicar, restaurar sem rede, imagem que sumiu) — `ui/AparenciaViewModelTest.kt`, `ui/AparenciaViewModel.kt`
- [x] T04 (R1, A1) Cores da web no tema e escolha de tema — `ui/Tema.kt`, `MainActivity.kt`
- [x] T05 (R2) Papel de carta nos cartões e no editor — `ui/PapelDeCarta.kt`
- [x] T06 (R3, R5) Tela "Aparência" e fundos na tela principal e no editor — `ui/TelaAparencia.kt`, `ui/TelaPrincipal.kt`, `ui/Editor.kt`
- [x] T07 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta.

Eixo da spec: R1 a R6 e A1 a A4 cobertos por 23 testes novos:
- 10 do cliente da galeria;
- 4 das preferências e do cache;
- 7 do ViewModel;
- 2 de tela.

Eixo de padrões:
- O lint barrou `readNBytes`, que só existe a partir do Android 13; a leitura com limite ficou manual.
- O aviso de fundo que sumiu usa um canal, para não se perder quando aparece antes de a tela escutar.
- Os ids da galeria são validados com o mesmo formato do serviço antes de virar nome de arquivo no cache.
