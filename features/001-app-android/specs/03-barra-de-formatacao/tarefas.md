# Tarefas da spec 03: barra de formatação

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

## Formatação

- [x] T01 (R2, R4, A1 a A4) Testes da função pura, um por formato e o limite — `dominio/FormatacaoTest.kt`
- [x] T02 (R2, R4) Implementação — `dominio/Formatacao.kt`

## Tela

- [x] T03 (R1, R3) Barra e botão "Aa" no editor — `ui/BarraDeFormatacao.kt`, `ui/Editor.kt`
- [x] T04 (R4) Limite também na digitação — `ui/NotasViewModel.kt`
- [x] T05 (R5, A5) Atalhos de teclado físico — `ui/Atalhos.kt`, `ui/TelaPrincipal.kt`
- [x] T06 (A1, A5) Teste da barra e dos atalhos com Compose — `ui/BarraDeFormatacaoTest.kt`
- [x] T07 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta. Eixo da spec: R1 a R5 e A1 a A5 cobertos (13 testes da função pura, 5 de tela com teclado simulado). Eixo de padrões: sem dependência nova; a raiz focável é necessária porque o Android não entrega teclas ao Compose sem um nó focado, e está comentada no código.
