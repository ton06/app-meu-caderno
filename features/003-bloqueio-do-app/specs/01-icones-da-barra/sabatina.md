# Sabatina: spec 01, ícones da barra

- Data de início: 2026-12-24
- Status: concluída (sem confirmação do usuário)

Modo de parada: **só no fim**. Nenhuma pergunta foi feita; cada resposta adota a recomendação da arquitetura e está marcada como **assumida**. Nenhuma delas é decisão do usuário.

## Decisões já tomadas pelo usuário

- A spec é separada e pequena.
- Os quatro símbolos da barra viram ícones vetoriais da mesma família, porque o de Fixadas destoa. Nada além disso muda.

## Fatos levantados

- Os símbolos atuais são texto (`✎`, 📌, `▦`, `★`), por isso crescem com o tamanho de fonte do Android. O emoji ignora a cor do tema.
- A barra já marca a aba escolhida com uma pílula atrás do símbolo. O contraste entre a pílula e a barra vai de 1,03:1 a 1,39:1, conforme o tema: sozinha, ela quase não se vê.
- O leitor de tela anuncia só o rótulo e o estado de seleção da aba; o símbolo é ignorado.
- A aba Perfil só aparece quando o app tem o registro de presença, o que sempre ocorre no uso normal.

## Decisões

- P1 (assumida): a aba escolhida mostra o ícone preenchido; as outras, o contorno. A pílula atual continua.
- P2 (assumida): Notas é uma folha com lápis; Fixadas, um alfinete; Calendário, uma folha de calendário sem número; Perfil, o busto de uma pessoa.
- P3 (assumida): os ícones têm tamanho fixo e não crescem com a fonte do Android; os rótulos continuam crescendo.
- P4 (assumida): as cores são as que a barra já usa em cada tema; nenhum tema muda.

## Rodada 1

❓ **P1** - **Seleção sem depender só da cor**: a aba escolhida deve mostrar o ícone preenchido, e as outras, o contorno?

➡ Recomendação: sim. A pílula quase não contrasta com a barra, então a diferença precisa estar na forma. Descartado: escurecer a pílula, porque mudaria as cores dos temas, fora do pedido.

**Resposta:** assumida — preenchido na escolhida, contorno nas demais, pílula mantida.

---

❓ **P2** - **Desenhos**: Notas como folha com lápis, Fixadas como alfinete, Calendário como folha de calendário e Perfil como pessoa?

➡ Recomendação: sim. São os símbolos da funcionalidade. Descartado para Notas: linhas com lápis, porque o desenho quase não muda quando preenchido.

**Resposta:** assumida — os quatro desenhos recomendados.

---

❓ **P3** - **Tamanho**: os ícones devem ter tamanho fixo, mesmo com a fonte do Android aumentada?

➡ Recomendação: sim. É o comportamento comum de ícones de barra e mantém a mesma proporção entre os quatro; quem aumenta a fonte continua com o rótulo maior.

**Resposta:** assumida — tamanho fixo; só o rótulo acompanha a fonte.

---

❓ **P4** - **Cores**: os ícones devem usar as cores que a barra já aplica em cada tema?

➡ Recomendação: sim. Elas já passam de 3:1 em todos os temas (o menor valor calculado é 5,11:1).

**Resposta:** assumida — cores atuais, sem ajuste de tema.
