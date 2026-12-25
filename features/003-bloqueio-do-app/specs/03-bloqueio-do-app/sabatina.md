# Sabatina: spec 03, bloqueio do app

- Data de início: 2026-12-24
- Status: concluída

Modo de parada: **só no fim**. Não houve perguntas ao usuário: cada resposta adota a recomendação e está marcada como **assumida**. Nenhuma é decisão dele, e a condução as leva a ele no fim. As decisões da [sabatina da funcionalidade](../../sabatina.md) continuam valendo e não são repetidas.

## Fatos levantados

- O Android tem uma tela própria de confirmação que aceita digital e bloqueio de tela da versão 8 à 17. O app não consegue limitar a biometria à digital ([pesquisa](../../../../docs/pesquisas/2026-12-24-autenticacao-do-aparelho.md)).
- Até o Android 11, Voltar na tela inicial encerra a tela do app; do 12 em diante, só a manda para segundo plano (mesma pesquisa).
- O impedimento de capturas do Android tem limites em alguns aparelhos (mesma pesquisa).
- Os avisos da sincronização se perdem quando a tela principal não está montada (`sinc/Sincronizacao.kt`). Os avisos das notas, da foto e da aparência esperam.
- A presença do dia é registrada quando o app aparece (`MainActivity.kt`).

## Decisões

- P1 (assumida, L1 da condução): o reconhecimento facial é aceito se o sistema o oferecer; o app não promete "só digital".
- P2 (assumida, L2 da condução): app encerrado pelo sistema conta como abertura nova, mesmo antes de 30 segundos.
- P3 (assumida): "fora de primeiro plano" é o app deixar de estar visível.
- P4 (assumida): sair com Voltar segue o sistema: onde ele encerra a tela, a volta é abertura nova.
- P5 (assumida): ao bloquear, a confirmação do aparelho abre sozinha uma vez; depois, só pelo botão.
- P6 (assumida): a tela bloqueada mostra só o nome do app, um texto fixo e o botão, no tema escolhido e sem plano de fundo.
- P7 (assumida): depois do desbloqueio, a pessoa volta à mesma tela e aba; perguntas de confirmação abertas são fechadas sem agir.
- P8 (assumida): o que a pessoa escolheu em um seletor do sistema vale, mesmo que a escolha passe de 30 segundos.
- P9 (assumida): sem bloqueio de tela, a opção continua visível e, ao tocar, explica o que configurar, sem atalho para as configurações.
- P10 (assumida): o aviso de bloqueio desativado fica até a pessoa confirmar que leu.
- P11 (assumida): avisos da sincronização que chegam com o app bloqueado aparecem depois do desbloqueio.
- P12 (assumida): a presença do dia continua contando quando o app aparece, mesmo bloqueado.
- P13 (assumida): a opção avisa que capturas ficam impedidas, e a proteção é a que o Android oferece, sem promessa para aparelhos que a descumpram.

## Rodada 1

❓ **P1** - **Reconhecimento facial**: se o sistema oferecer o rosto na tela de confirmação, o app aceita?

➡ Recomendação: sim. O app não tem como restringir à digital. A alternativa seria aceitar só o bloqueio de tela, o que tiraria a digital pedida.

**Resposta:** assumida — aceita o que o sistema oferecer, sem prometer só digital.

---

❓ **P2** - **App encerrado pelo sistema**: conta como abertura nova, mesmo antes de 30 segundos?

➡ Recomendação: sim. Na dúvida, proteger; e guardar o horário no aparelho para poupar um desbloqueio raro não compensa.

**Resposta:** assumida — conta como abertura nova.

---

❓ **P3** - **Fora de primeiro plano**: o prazo começa quando o app deixa de estar visível?

➡ Recomendação: sim. Em tela dividida ou sob um diálogo do sistema, a pessoa ainda vê o diário, e bloquear seria incômodo. Apagar a tela conta.

**Resposta:** assumida — o prazo começa quando o app deixa de estar visível.

---

❓ **P4** - **Sair com Voltar**: vale o que o Android de cada versão faz?

➡ Recomendação: sim. Até o Android 11 a volta pede desbloqueio na hora; do 12 em diante, só após 30 segundos. Uniformizar exigiria mudar o comportamento do botão Voltar.

**Resposta:** assumida — segue o sistema.

---

❓ **P5** - **Quem inicia a confirmação**: ela abre sozinha ao bloquear?

➡ Recomendação: sim, uma vez por bloqueio. Poupa um toque em toda abertura. Repetir depois de um cancelamento prenderia a pessoa em um laço.

**Resposta:** assumida — abre sozinha uma vez; depois, pelo botão.

---

❓ **P6** - **Tela bloqueada**: só nome do app, texto fixo e botão, sem plano de fundo nem conta?

➡ Recomendação: sim. O plano de fundo pode ser uma foto pessoal, e o critério C1 proíbe imagens.

**Resposta:** assumida — nada da pessoa aparece, além do tema de cores.

---

❓ **P7** - **Para onde a pessoa volta**: mesma tela e aba, com perguntas de confirmação fechadas?

➡ Recomendação: sim. Uma pergunta como "Excluir esta nota?" não deve esperar por quem desbloquear; fechá-la não perde nada.

**Resposta:** assumida — mesma tela e aba; perguntas fechadas sem agir.

---

❓ **P8** - **Seletor do sistema**: uma foto escolhida depois de mais de 30 segundos no seletor é usada?

➡ Recomendação: sim. A escolha foi feita por quem estava com o app aberto; perdê-la pareceria defeito.

**Resposta:** assumida — a escolha vale, e o resultado aparece depois do desbloqueio.

---

❓ **P9** - **Aparelho sem bloqueio de tela**: a opção fica visível e explica o pré-requisito ao toque?

➡ Recomendação: sim. Uma opção desativada não diz o que falta. Um botão para as configurações não foi pedido e fica de fora.

**Resposta:** assumida — opção visível, com explicação.

---

❓ **P10** - **Aviso de desativação**: fica até a pessoa confirmar que leu?

➡ Recomendação: sim. É uma perda de proteção, e uma mensagem passageira pode não ser vista.

**Resposta:** assumida — o aviso volta a cada abertura até ser confirmado.

---

❓ **P11** - **Avisos da sincronização**: esperam o desbloqueio?

➡ Recomendação: sim. A sincronização começa na abertura e costuma terminar antes do desbloqueio. Sem isso, quem liga o bloqueio quase nunca veria um aviso de conflito.

**Resposta:** assumida — aparecem depois do desbloqueio.

---

❓ **P12** - **Presença do dia**: abrir sem desbloquear conta?

➡ Recomendação: sim, como hoje. Mudar a regra de conquistas está fora do pedido.

**Resposta:** assumida — não muda.

---

❓ **P13** - **Limite das capturas**: usar a proteção do Android, sem prometer que todo aparelho a cumpra?

➡ Recomendação: sim. O Google declara falhas em alguns aparelhos, e não há outro recurso público. A opção avisa que capturas ficam impedidas, para a pessoa não estranhar.

**Resposta:** assumida — proteção do Android, com aviso na opção.
