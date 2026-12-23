# Tarefas da spec 02: temas

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

- [x] T01 (R2, R3, R5, A2, A3) Teste: nomes gravados, tema efetivo e pauta por tema — `dominio/TemaTest.kt`
- [x] T02 (R2, R3, R5) Implementação — `dominio/Aparencia.kt`
- [x] T03 (R4, A4) Teste: contraste dos textos em todos os temas — `ui/ContrasteTest.kt`
- [x] T04 (R4, R7) Cores dos dez temas novos, ajuste das atuais e serifa — `ui/Tema.kt`, `ui/PapelDeCarta.kt`
- [x] T05 (R1, R2, R5, R6, A1, A5, A6) Teste: amostras e "Papel de carta" desativado — `ui/TelaAparenciaTest.kt`
- [x] T06 (R1, R5, R6) Implementação — `ui/TelaAparencia.kt`
- [x] T07 (R8) Barra de status conforme o tema — `MainActivity.kt`
- [x] T08 Conferir as telas em imagem em cada tema
- [x] T09 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta.

Eixo da spec, com os testes que comprovam cada item:
- R1, R2, A1: `trezeOpcoesNaOrdemDaTela` e `amostraEscolhidaFicaMarcadaEGravada`.
- R2, A2: `nomesDaVersaoAnteriorContinuam`.
- R3, A3: `sistemaSegueOTelefoneEOsOutrosNao`.
- R4, A4: `textoLegivelEmTodosOsTemas`, que mede 32 pares de texto e fundo em cada um dos 12 temas.
- R5, R6, A5, A6: `temasDePapelMandamNaPautaSemMudarAEscolha`.
- R7: conferido em imagem.

Eixo de padrões:
- O teste de contraste mostrou que o Claro da 0.1.0 tinha textos de até 3,1:1. O texto de apoio, o destaque e o vermelho dele foram escurecidos, e o texto de apoio do Escuro, clareado (P4 da sabatina). O tom é o mesmo.
- As telas de Notas foram desenhadas em imagem nos 12 temas; editor, perfil e Aparência, em dois ou três. Isso revelou que a folha pautada encolhia nas notas curtas; agora ela ocupa o cartão.

Não executado: R8 (ícones da barra de status) e a serifa num telefone de verdade.
