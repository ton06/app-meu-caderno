# Tarefas da spec 03: foto de perfil

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

- [x] T01 (R4, R5, R6, A3, A4, A5, A6) Teste: guardar, reabrir, girar, limpar metadados e recusar — `ui/FotoViewModelTest.kt`
- [x] T02 (R4, R5, R6) Implementação — `dados/FotoDePerfil.kt`, `dados/Leitura.kt`, `ui/FotoViewModel.kt`
- [x] T03 (R1, R2, R3, A1, A2) Teste: escolher e remover pelo perfil, e a foto no botão da conta — `ui/TelaPerfilTest.kt`, `ui/BotaoDaContaTest.kt`
- [x] T04 (R1, R2, R3) Implementação — `ui/TelaPerfil.kt`, `ui/TelaPrincipal.kt`, `MainActivity.kt`, `CadernoApp.kt`
- [x] T05 Conferir o perfil em imagem
- [x] T06 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta.

Eixo da spec, com os testes que comprovam cada item:
- R1, R3, A1, A2: `escolherERemoverAFoto`, com um seletor de mentira no lugar do Android.
- R2: `escolherERemoverAFoto` no perfil e `fotoTomaOLugarDaInicialSoComServidor` no botão da conta.
- R4, A3: `guardaReduzidaEContinuaDepoisDeReabrir` e `removerApagaDoAparelho`.
- R5, A4: `fotoDeLadoFicaEmPeESemLocalizacao` e `fotoEspelhadaEDesfeita`.
- R6, A5, A6: `arquivoInvalidoMantemAFotoAnterior` e `acimaDe30MbERecusada`.

Eixo de padrões:
- O lint avisa (sem barrar) que o leitor de metadados do Android tem falhas conhecidas em versões antigas e sugere uma biblioteca. O app começa no Android 8, lê um campo só e, se a leitura falhar, usa a foto sem girar; por isso não entrou dependência nova (princípio 4). Rever se aparecer foto na posição errada.
- A leitura com limite de bytes saiu do `AparenciaViewModel` e agora serve à foto e aos planos de fundo.

Não executado: o seletor de fotos de verdade e uma foto tirada por uma câmera, num telefone.
