# Sabatina: bloqueio do app e unidade visual da barra inferior

- Data de início: 2026-12-24
- Status: concluída

Modo de parada: **só no fim**. Sem perguntas ao usuário durante o trabalho, cada resposta abaixo adota a recomendação e está marcada como **assumida**. Nenhuma dessas respostas é apresentada como decisão dele.

## Decisões já tomadas pelo usuário

- A funcionalidade 003 reúne o bloqueio por digital/padrão e a correção visual da barra inferior.
- Os quatro símbolos da barra — Notas, Fixadas, Calendário e Perfil — serão trocados por ícones vetoriais da mesma família.
- A divisão em specs fica para a arquitetura; a correção dos ícones será uma spec separada e pequena.

## Fatos levantados

- A barra inferior tem as abas Notas, Fixadas, Calendário e Perfil, nesta ordem. Seus símbolos atuais são caracteres de texto; Fixadas usa o emoji de alfinete (`app/src/main/java/io/github/ton06/caderno/ui/TelaPrincipal.kt`).
- O mesmo emoji aparece no cartão de nota (`app/src/main/java/io/github/ton06/caderno/ui/CartaoNota.kt`). A funcionalidade 002 decidiu que o símbolo de fixação é um alfinete no cartão e na aba.
- Não há bloqueio do app nem entrada por compartilhamento ou atalho de tela inicial no manifesto atual. A entrada externa existente é o lançador; há atalhos de teclado físico dentro do app.
- A sincronização roda ao abrir, depois de alterações e periodicamente, inclusive com o app fechado (`app/src/main/java/io/github/ton06/caderno/sinc/`).
- O texto em edição fica no estado do editor e ainda não é guardado automaticamente ao sair do app (`app/src/main/java/io/github/ton06/caderno/ui/NotasViewModel.kt`).
- A constituição exige que nenhuma nota se perca, paridade com o Caderno web e suporte ao Android 8 ou posterior. O bloqueio é uma proteção adicional do app e não exige mudança na web.

## Decisões

- P1 (assumida): o bloqueio vem desligado, inclusive para quem atualiza; a ativação fica no Perfil e não muda notas nem demais configurações.
- P2 (assumida): o desbloqueio aceita digital cadastrada ou o bloqueio de tela do aparelho — desenho, PIN ou senha — sempre com alternativa entre os métodos disponíveis.
- P3 (assumida): sem bloqueio de tela não é possível ativar; sem digital, desenho/PIN/senha bastam, e a pessoa nunca perde acesso às notas por não ter digital.
- P4 (assumida): pede desbloqueio em toda abertura nova do app e ao voltar depois de 30 segundos ou mais fora de primeiro plano; antes disso, retoma sem pedir.
- P5 (assumida): ligar e desligar exigem uma confirmação de identidade bem-sucedida na hora, mesmo se o app acabou de ser desbloqueado.
- P6 (assumida): falha ou cancelamento mantém o app bloqueado, sem mostrar conteúdo; é possível tentar de novo, trocar de método disponível ou sair do app, sem limite próprio de tentativas.
- P7 (assumida): se a digital for removida, o bloqueio de tela continua valendo; se todo bloqueio de tela for removido, o bloqueio do app é desativado com aviso, sem apagar nem reter notas.
- P8 (assumida): com o bloqueio ligado, a lista de apps recentes não mostra o conteúdo e capturas ou gravações de tela do app são impedidas, inclusive depois do desbloqueio.
- P9 (assumida): ao sair de primeiro plano, qualquer texto em edição é preservado como rascunho no aparelho e restaurado no editor; ele não vira nota nem sincroniza sem a ação de guardar.
- P10 (assumida): a sincronização em segundo plano continua com o app bloqueado, sem pedir desbloqueio e sem mostrar notas; rascunhos não entram nela.
- P11 (assumida): toda entrada no app passa pelo mesmo bloqueio; os atalhos de teclado só funcionam depois do desbloqueio, e nenhum atalho ou compartilhamento novo será criado.
- P12 (assumida): os quatro ícones terão a mesma família, traço, proporção e tratamento de seleção; Fixadas continua representada por um alfinete e Perfil passa a ser representado por uma pessoa.
- P13 (assumida): ordem, rótulos, ações e alfinete do cartão não mudam; os ícones precisam ser reconhecíveis e legíveis em todos os temas, sem depender só da cor para indicar seleção.
- P14 (assumida): a proteção é contra acesso casual pela interface do app; não protege dados fora dela, o servidor, a web ou outros aparelhos, nem contra quem conhece o desbloqueio do aparelho ou controla um aparelho comprometido.
- P15 (assumida): todo o trabalho fica no repositório `app`; `home-lab` não recebe mudanças.
- P16 (assumida): com o bloqueio ligado, o app aplica a proteção do Android em todas as suas telas, diálogos e menus, inclusive depois do desbloqueio, sem garantir que todo aparelho a cumpra; substitui a promessa absoluta de P8.
- P17 (assumida): o app não oferece nem promete reconhecimento facial, mas aceita o que o sistema oferecer na tela de confirmação; substitui a exclusão do rosto registrada em P14.

## Rodada 1

❓ **P1** - **Ativação e atualização**: o bloqueio deve vir desligado, com ativação opcional no Perfil, e a atualização deve preservar notas e configurações sem exigir autenticação?

➡ Recomendação: sim. Proteção opcional não pode bloquear quem atualiza nem mudar o comportamento de quem não pediu o recurso.

**Resposta:** assumida — vem desligado; a ativação é opcional no Perfil e a atualização não exige autenticação.

---

❓ **P2** - **O que “digital/padrão” aceita**: deve aceitar digital cadastrada e, como alternativa, qualquer bloqueio de tela do aparelho — desenho, PIN ou senha?

➡ Recomendação: sim. A pessoa pode escolher o método disponível, e “padrão” não fica restrito ao desenho.

**Resposta:** assumida — digital ou desenho/PIN/senha do aparelho, com alternativa entre os métodos disponíveis.

---

❓ **P3** - **Aparelho sem digital ou sem bloqueio de tela**: sem digital, os demais métodos bastam; sem nenhum bloqueio de tela, a opção explica o pré-requisito e orienta a configuração antes de ativar?

➡ Recomendação: sim. Não se deve exigir hardware de digital nem criar uma segunda senha; sem método seguro do aparelho, o bloqueio simplesmente não é ativado.

**Resposta:** assumida — digital é opcional; bloqueio de tela é pré-requisito e sua ausência não impede o acesso às notas.

---

❓ **P4** - **Quando pedir de novo**: toda abertura nova exige desbloqueio, e a volta de segundo plano exige somente depois de 30 segundos?

➡ Recomendação: sim, com tolerância única de 30 segundos fora de primeiro plano. Evita atrito em trocas rápidas sem deixar o diário aberto por muito tempo; não haverá vários prazos para configurar.

**Resposta:** assumida — abertura nova sempre bloqueia; retorno antes de 30 segundos não pede, e a partir de 30 segundos pede.

---

❓ **P5** - **Confirmação para ligar e desligar**: as duas ações devem exigir autenticação bem-sucedida naquele momento?

➡ Recomendação: sim. Isso confirma que o método funciona antes de ligar e impede que alguém com o app temporariamente aberto desligue a proteção.

**Resposta:** assumida — ligar e desligar exigem nova confirmação de identidade.

---

❓ **P6** - **Falha, cancelamento e tentativas**: autenticação falha ou cancelada deixa a tela bloqueada, com nova tentativa e escolha de outro método disponível, sem bloqueio adicional por número de tentativas?

➡ Recomendação: sim. Os limites e avisos do próprio aparelho bastam; um limite próprio aumentaria o risco de a pessoa ficar sem acesso às notas.

**Resposta:** assumida — nenhum conteúdo é liberado; pode tentar de novo, trocar de método ou sair, sem limite próprio.

---

❓ **P7** - **Mudança ou remoção dos métodos do aparelho**: remover a digital mantém o acesso pelo bloqueio de tela; remover todo bloqueio de tela desativa o bloqueio do app e avisa na próxima abertura?

➡ Recomendação: sim. É a saída que nunca prende as notas atrás de um método que deixou de existir. A desativação precisa ser explícita para a pessoa, não silenciosa.

**Resposta:** assumida — fallback para o bloqueio de tela; sem nenhum método, o bloqueio do app é desativado com aviso e as notas continuam acessíveis.

---

❓ **P8** - **Apps recentes, capturas e gravações**: enquanto o bloqueio estiver ligado, o conteúdo deve ficar oculto na lista de recentes e capturas ou gravações de tela devem ser impedidas?

➡ Recomendação: sim, durante todo o uso e não só na tela bloqueada. Uma miniatura ou captura depois do desbloqueio não deve contornar a privacidade pedida.

**Resposta:** assumida — conteúdo oculto nos recentes e capturas/gravações impedidas enquanto a opção estiver ligada.

## Rodada 2

As respostas assumidas na rodada 1 fecham os métodos e os momentos de bloqueio. Esta rodada cobre os efeitos sobre escrita, sincronização, entradas no app e a entrega visual.

❓ **P9** - **Texto em edição ao bloquear**: ao sair de primeiro plano, o texto não guardado deve ser preservado como rascunho local e devolvido ao editor depois do desbloqueio, sem criar ou sincronizar uma nota automaticamente?

➡ Recomendação: sim. O rascunho preserva inclusive alterações de uma nota existente e sobrevive ao fechamento do app. Guardar ou descartar continua sendo uma escolha da pessoa; o bloqueio nunca descarta texto.

**Resposta:** assumida — rascunho local automático e restauração no editor, sem publicação nem sincronização automática e sem duplicar notas.

---

❓ **P10** - **Sincronização com o app bloqueado**: a sincronização já existente deve continuar em segundo plano, sem autenticação e sem exibir conteúdo?

➡ Recomendação: sim. O bloqueio protege a interface, não deve interromper a entrega das notas nem transformar uma rotina automática em pedido de autenticação. Rascunhos ainda não guardados ficam de fora.

**Resposta:** assumida — sincronização continua; nenhuma nota aparece por causa dela e rascunhos não sincronizam.

---

❓ **P11** - **Entradas e atalhos**: o lançador e qualquer retorno ao app devem passar pela mesma regra de bloqueio, e os atalhos de teclado só podem agir depois do desbloqueio?

➡ Recomendação: sim. Hoje não há entrada por compartilhamento ou atalho de tela inicial; esta funcionalidade não deve criar essas entradas, apenas impedir caminhos que contornem a proteção.

**Resposta:** assumida — mesma proteção em toda entrada existente; nenhum atalho ou compartilhamento novo.

---

❓ **P12** - **Desenho dos quatro ícones**: Notas, Fixadas, Calendário e Perfil devem usar símbolos da mesma família, com traço, proporção e seleção coerentes; Fixadas mantém o alfinete e Perfil usa uma pessoa?

➡ Recomendação: sim. Notas pode ser representada por uma nota/lápis e Calendário por um calendário. Uma pessoa comunica Perfil melhor que a estrela atual; o alfinete preserva a decisão da funcionalidade 002.

**Resposta:** assumida — quatro ícones vetoriais da mesma família, com alfinete em Fixadas e pessoa em Perfil.

---

❓ **P13** - **Comportamento e acessibilidade da barra**: a mudança deve ser somente visual, mantendo ordem, rótulos e ações, com leitura adequada em todos os temas e seleção perceptível sem depender só da cor?

➡ Recomendação: sim. O alfinete do cartão também permanece como está, pois o pedido é sobre a barra. Contraste mínimo de 3:1 para os símbolos e nomes acessíveis preservados tornam a mudança verificável.

**Resposta:** assumida — só os quatro símbolos da barra mudam; contraste mínimo 3:1, seleção não dependente só de cor e descrições preservadas.

---

❓ **P14** - **Limites da proteção**: deve ficar explícito que o recurso impede acesso casual pela interface, mas não protege dados fora do app nem contra quem conhece o desbloqueio do aparelho?

➡ Recomendação: sim. Também ficam fora senha própria do app, bloqueio de notas individuais, prazo configurável, reconhecimento facial e mudanças no servidor ou na web. Isso evita prometer mais segurança do que a entrega oferece.

**Resposta:** assumida — limites declarados em “Fora do escopo”, sem nova credencial, criptografia de dados ou expansão para outras superfícies.

---

❓ **P15** - **Repositórios envolvidos**: toda a entrega deve ficar no repositório `app`, sem trabalho em `home-lab`?

➡ Recomendação: sim. As duas mudanças são de comportamento e apresentação do app Android; a paridade não exige que a web ganhe bloqueio ou os mesmos ícones.

**Resposta:** assumida — somente `app`.

## Rodada 3

Esta rodada corrige duas promessas que ultrapassam o que o Android permite.

❓ **P16** - **Limite da proteção contra capturas e gravações**: o critério deve exigir que o app aplique a proteção do Android em todas as suas telas, diálogos e menus, sem prometer que todo aparelho a cumpra?

➡ Recomendação: sim. O Google declara falhas dessa proteção em alguns aparelhos, e o app só consegue aplicar o recurso oferecido pelo sistema. Esta decisão substitui a promessa absoluta de P8 e do C8.

**Resposta:** assumida — aplicação da proteção do Android em todas as telas, diálogos e menus, inclusive depois do desbloqueio, sem garantia de cumprimento em todo aparelho.

---

❓ **P17** - **Reconhecimento facial oferecido pelo sistema**: o app deve deixar de excluir a confirmação pelo rosto quando for o sistema que a oferecer, sem oferecer nem prometer esse método?

➡ Recomendação: sim. O app não consegue restringir a confirmação à digital; excluir o rosto oferecido pelo sistema criaria uma promessa impossível de cumprir. Esta decisão substitui a exclusão do reconhecimento facial registrada em P14.

**Resposta:** assumida — o app não oferece nem promete o rosto, mas aceita o que o sistema oferecer na tela de confirmação.
