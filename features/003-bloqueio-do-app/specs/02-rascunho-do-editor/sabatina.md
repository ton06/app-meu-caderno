# Sabatina: spec 02, rascunho do editor

- Data de início: 2026-12-24
- Status: concluída

Modo de parada: **só no fim**. Nenhuma pergunta foi feita ao usuário; cada resposta adota a recomendação da arquitetura e está marcada como **assumida**. Nenhuma é decisão dele. O que já estava em [funcionalidade.md](../../funcionalidade.md) não se repete aqui.

## Fatos levantados

- O editor tem só texto. O app não tem anexos, e a web também não (funcionalidade 001).
- O texto em edição vive só na memória: sobrevive a girar a tela, mas não ao encerramento do app.
- "Cancelar" fecha o editor sem perguntar. Abrir outra nota com texto não guardado pergunta antes de descartar.
- Hoje, trocar de servidor com o editor aberto mantém o texto na tela, e guardar o manda para o espaço novo.
- Hoje, se a sincronização muda a nota aberta no editor, guardar apaga essa mudança em silêncio. Se ela remove a nota, guardar não faz nada e não avisa.
- Um conflito de sincronização já vira cópia com `#cópia-em-conflito` (funcionalidade 001, spec 05).

## Decisões

- P1 (assumida, L3): nota original excluída: o rascunho volta como nota nova, com aviso.
- P2 (assumida, L3): nota original alterada: guardar mantém o texto do rascunho na nota e a outra versão vira cópia com `#cópia-em-conflito`, com aviso.
- P3 (assumida, L4): há um rascunho por espaço; trocar de espaço fecha o editor, preserva o texto e avisa.
- P4 (assumida): o rascunho também é gravado durante a escrita, não só ao sair.
- P5 (assumida): guardar, cancelar, confirmar o descarte e excluir a nota em edição apagam o rascunho.
- P6 (assumida): voltam o texto e a nota a que pertence; cursor no fim e barra de formatação recolhida.
- P7 (assumida): editor aberto sem mudança não gera rascunho.
- P8 (assumida): enviar as notas do aparelho a um servidor não leva o rascunho.
- P9 (assumida): se a gravação falhar, o texto continua no editor e a pessoa é avisada.

## Rodada 1

❓ **P1** - **Nota original excluída**: o rascunho deve voltar como nota nova?

➡ Recomendação: sim, com aviso. Descartar o texto violaria o princípio 1; ressuscitar a nota desfaria uma exclusão pedida.

**Resposta:** assumida (L3).

---

❓ **P2** - **Nota original alterada**: ao guardar, a nota fica com o texto do rascunho e a outra versão vira cópia?

➡ Recomendação: sim, com aviso. É a regra que a sincronização já usa. Descartado: perguntar qual versão fica, porque exige uma tela de comparação e uma escolha errada perde texto.

**Resposta:** assumida (L3).

---

❓ **P3** - **Troca de servidor**: cada espaço guarda o seu rascunho, e a troca fecha o editor com um aviso?

➡ Recomendação: sim. O texto não vai parar em outra conta. Sem o aviso, quem conecta um servidor no meio da escrita acharia que perdeu o texto. Descartado: um rascunho único que acompanha a pessoa.

**Resposta:** assumida (L4).

---

❓ **P4** - **Quando gravar**: também durante a escrita?

➡ Recomendação: sim, em até 1 segundo depois da última mudança. Falha do app ou bateria esgotada não avisam antes. Descartado: gravar só ao sair.

**Resposta:** assumida.

---

❓ **P5** - **Quando apagar**: ao guardar, cancelar, confirmar o descarte ou excluir a nota em edição?

➡ Recomendação: sim, e em nenhum outro momento, nem por tempo. "Cancelar" continua sem pergunta, como hoje.

**Resposta:** assumida.

---

❓ **P6** - **O que volta além do texto**: basta saber a que nota ele pertence?

➡ Recomendação: sim. Não há anexos. O cursor vai para o fim, para continuar escrevendo. A busca e o formulário do servidor, que tem senha, não são rascunho.

**Resposta:** assumida.

---

❓ **P7** - **Editor sem mudança**: não gera rascunho?

➡ Recomendação: não gera. Não há nada a perder, e o app não deve reabrir um editor em que ninguém escreveu.

**Resposta:** assumida.

---

❓ **P8** - **Enviar notas do aparelho para um servidor**: o rascunho fica no aparelho?

➡ Recomendação: sim. A pergunta do app fala em notas, e o servidor pode já ter um rascunho. Se a nota original foi enviada, vale P1.

**Resposta:** assumida.

---

❓ **P9** - **Falha ao gravar**: manter o texto na tela e avisar?

➡ Recomendação: sim, uma vez por sequência de falhas, tentando de novo na mudança seguinte.

**Resposta:** assumida.
