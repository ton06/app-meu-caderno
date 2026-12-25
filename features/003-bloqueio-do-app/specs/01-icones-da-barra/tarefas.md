# Tarefas da spec 01: ícones da barra

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

Caminhos abreviados: `ui/` em testes é `app/src/test/java/io/github/ton06/caderno/ui/`; em código, `app/src/main/java/io/github/ton06/caderno/ui/`.

## Testes antes do código

- [x] T01 (R2, A2) Teste: com `GraphicsMode.NATIVE` e `presenca` informada, capturar a barra em cada tema, menos Sistema, e conferir na área acima do rótulo que o ícone e o fundo usam os pares de cores de D5, com a aba escolhida e sem ela. Deve falhar hoje pelo emoji — `ui/BarraInferiorTest.kt`
- [x] T02 (R1, R3, A1, A3) Teste: para cada aba, a forma do ícone, separada do fundo e sem considerar a cor, muda entre escolhida e não escolhida. Deve falhar hoje, porque o símbolo é o mesmo — `ui/BarraInferiorTest.kt`
- [x] T03 (R7, A7) Teste: a área ocupada pelo ícone é igual com a fonte em 100% e em 200%. Deve falhar hoje, porque o símbolo é texto — `ui/BarraInferiorTest.kt`
- [x] T04 (R4, R5, A4, A5) Teste de preservação, que já passa hoje: rótulos na ordem, cada toque abre a tela correspondente, só a aba tocada fica selecionada e nenhuma tem descrição além do rótulo — `ui/BarraInferiorTest.kt`
- [x] T05 [P] (R2, A2) Renomear os pares "conta" e "apoio/menu" para indicar que também cobrem os ícones da barra, mantendo os 4,5:1 — `ui/ContrasteTest.kt`

## Implementação

- [x] T06 [P] (R1, R3) Criar os oito vetores listados no plano, sem a linha `android:tint` e com comentário de origem e licença — `app/src/main/res/drawable/ic_aba_*.xml`
- [x] T07 (R1, R3, R5, R7) Trocar `simbolo` pelos dois recursos no enum `Aba` e usar `Icon` com `painterResource` e `contentDescription = null`, conforme a seleção. Depende de T06; T01 a T04 passam — `ui/TelaPrincipal.kt`

## Fechamento

- [x] T08 (R6, A6) Confirmar que `CartaoNota.kt` não mudou e que o teste existente de "📌 Fixada" passa — `ui/TelaNotasTest.kt`
- [x] T09 (R1, R3, A1, A3) Ver em imagem a barra em Claro, Preto e Papel antigo, em cores e em tons de cinza, e registrar o resultado aqui — sem arquivo novo no repositório
- [x] T10 Rodar `scripts/gradle.sh testDebugUnitTest lintDebug assembleDebug` e conferir o CI

## Resultado de T09

Conferido nas imagens geradas em 25/12 às 07:35 (fora do repositório), a partir da troca dos ícones:

- Cores: `/tmp/opencode/imagens/folha.png` e `barra_<TEMA>_<ABA>.png` em Claro, Preto e Papel antigo. Os quatro ícones são vetoriais da mesma família (folha com lápis, alfinete, calendário, pessoa). O escolhido aparece preenchido sobre a pílula e os demais em contorno, legíveis nos três temas. Nenhum emoji ou caractere de texto no lugar.
- Tons de cinza: `/tmp/opencode/imagens/cinza/folha.png` e `cinza/barra_<TEMA>_<ABA>.png`, geradas das anteriores. A seleção continua perceptível pela forma (preenchido contra contorno) e pela pílula nos três temas.
