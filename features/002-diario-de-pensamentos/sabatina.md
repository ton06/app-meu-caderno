# Sabatina: funcionalidade 002, Meu diário de pensamentos

- Data de início: 2026-12-22
- Status: concluída

Pedido de origem: mudar o nome do app para "Meu diário de pensamentos"; uma nova logo; mais opções de tema, com temas coloridos e outros que pareçam um diário de papel; "Nova nota" virar um botão de +; foto de perfil; mensagens fixadas; data e hora da inclusão da nota.

Fatos levantados no app e no Caderno web antes das perguntas:

- **Nome:** "Caderno" aparece no ícone, no topo do app, no título das Releases, no README e na frase da lista vazia. O Caderno web tem o próprio nome, no `home-lab`.
- **Atualização:** a versão 0.1.0 já foi publicada. Se a identificação interna do app mudar, o Android instala outro app ao lado do atual, sem as notas que estão só no aparelho.
- **Logo:** a atual é um "m" claro sobre verde, igual à da web.
- **Temas:** há Sistema, Claro e Escuro, com as cores da web. "Papel de carta" é uma opção separada, que desenha pauta e margem. A web só tem claro e escuro.
- **Nova nota:** hoje é um cartão no topo da lista com "No que você está pensando?". A frase e o editor junto da lista vieram do pedido de ajuste da funcionalidade 001 (P5).
- **Perfil:** mostra a inicial do nome num círculo, também na web.
- **Fixadas:** já dá para fixar e desafixar, filtrar as fixadas e vê-las no topo da lista. Não há separação visual entre fixadas e as demais, só a cor do cartão.
- **Data:** o cartão mostra a última alteração, só com a hora no mesmo dia e só com a data nos outros. Fixar uma nota também conta como alteração. A data de criação já fica guardada e sincronizada para todas as notas, e o calendário já a usa.
- **Paridade:** a constituição (princípio 2) exige que o app tenha tudo o que a web tem. O app pode ter mais do que a web.

## Decisões

- P1: o problema é que o app parece uma ferramenta genérica de notas, e não um diário pessoal, para quem escreve no celular todo dia.
- P2: o trabalho é só no `app`; o Caderno web não muda.
- P3: "Meu diário de pensamentos" dentro do app e nas Releases; "Meu diário" embaixo do ícone; a identificação interna não muda.
- P4: (a) diário fechado com fita marcadora e balão de pensamento; o desenho é aprovado entre três esboços.
- P5: entram Rosa, Lavanda, Oceano e Pôr do sol, mais tons pastéis e um segundo tema escuro, próximo do preto; Sistema, Claro e Escuro continuam. Detalhes na P13 e na P14.
- P6: (b) dois temas de papel: "Diário de papel" (creme, pauta, margem vermelha, tinta azul-escura, serifa) e "Papel antigo" (amarelado, sem pauta, tinta marrom).
- P7: botão flutuante de + na aba Notas no lugar do cartão do topo; a frase fica como dica no editor.
- P8: uma foto de perfil para o app todo, só no aparelho.
- P9: Fixadas vira um item do menu da base, junto de Notas, Calendário e Perfil. Detalhes na P12.
- P10: o cartão mostra só a data e a hora de criação, também nas notas antigas.
- P11: ordem: (1) botão +, data e hora e fixadas; (2) temas; (3) foto; (4) nome e logo.
- P12: menu da base com Notas, Fixadas, Calendário e Perfil; saem os botões "Todas" e "Fixadas"; em Notas as fixadas continuam no topo; a aba Fixadas tem busca e não tem o botão +.
- P13: (b) quatro temas vivos (Rosa, Lavanda, Oceano, Pôr do sol) e três pastéis (Menta, Pêssego, Azul-bebê); 13 opções no total.
- P14: o tema "Preto" é escolhido à mão; "Sistema" continua com o Escuro atual.
- P15: "Papel de carta" vale para os outros temas; fica sempre ligado no Diário de papel e sempre desligado no Papel antigo, com a opção desativada e o motivo na tela; a escolha anterior volta ao trocar de tema.
- P16: critérios de sucesso e itens fora do escopo aceitos como escritos na pergunta.
- Confirmação do resumo (2026-12-22): entendimento aceito; o símbolo ✳ das fixadas vira um alfinete, no cartão e na aba.

## Rodada 1

❓ **P1** - **O problema**: o que motiva a mudança é que o app funciona, mas parece uma ferramenta genérica de notas, e não um diário pessoal? Quem sente isso é quem escreve no celular todo dia?

➡ Recomendação: sim. Esse vira o problema da funcionalidade, e os sete itens são avaliados por ele.

**Resposta:** Sim

---

❓ **P2** - **Repositórios**: o trabalho é só no app, e o Caderno web continua com o nome, a logo e os temas de hoje?

➡ Recomendação: sim, só `app`. A paridade exige que o app acompanhe a web, não o contrário. A web pode ganhar uma funcionalidade própria depois.

**Resposta:** Sim

---

❓ **P3** - **Nome embaixo do ícone**: "Meu diário de pensamentos" tem 25 letras, e a tela inicial do telefone deve cortá-lo. Uso o nome completo dentro do app e nas Releases, e "Meu diário" embaixo do ícone?

➡ Recomendação: sim. A identificação interna não muda, para a atualização manter as notas.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Logo**: qual é a ideia?

- (a) um diário fechado, com fita marcadora e um balão de pensamento;
- (b) um diário aberto com uma pena ou caneta;
- (c) só um balão de pensamento com linhas de pauta;
- (d) uma imagem ou ideia sua.

➡ Recomendação: (a). Junta "diário" e "pensamentos" e continua legível em tamanho pequeno. Você aprova o desenho entre três esboços antes de ele entrar no app.

**Resposta:** A

---

❓ **P5** - **Temas coloridos**: acrescento Rosa, Lavanda, Oceano e Pôr do sol, todos claros, e mantenho Sistema, Claro e Escuro?

➡ Recomendação: sim. Quatro cores bem distintas bastam para começar. Diga se quer outra cor ou uma versão escura de alguma.

**Resposta:** Siga a recomendação, pode adicinar tons pasteis também, e outra versão escura mais proximo do preto

---

❓ **P6** - **Diário de papel**: quantos temas desse tipo, e com qual aparência?

- (a) um: folha creme pautada, margem vermelha, tinta azul-escura e letra com serifa;
- (b) dois: o da (a) e um "Papel antigo", com folha amarelada sem pauta e tinta marrom;
- (c) os da (b), com letra que imita escrita à mão.

➡ Recomendação: (b). Você pediu "outros" no plural, e os dois ficam bem diferentes. A letra manuscrita cansa em textos longos.

**Resposta:** B

---

❓ **P7** - **Botão +**: um botão flutuante no canto inferior direito da aba Notas substitui o cartão do topo, e "No que você está pensando?" fica só como dica dentro do editor?

➡ Recomendação: sim. O editor continua abrindo junto da lista, como no pedido anterior, e sobra mais espaço para as notas.

**Resposta:** Siga a recomendação

---

❓ **P8** - **Foto de perfil**: a foto fica só neste aparelho, uma só para o app todo, sem ir para o servidor?

➡ Recomendação: sim. Funciona sem servidor e sem rede. A desvantagem é que ela não aparece na web nem em outro aparelho, e some se o app for desinstalado.

**Resposta:** Siga a recomendação

---

❓ **P9** - **Mensagens fixadas**: como fixar já existe, o que falta é uma seção "Fixadas" separada no topo da lista e um símbolo de alfinete mais claro?

➡ Recomendação: sim. Se você pensou em outra coisa, como fixar uma frase no topo do app ou na tela inicial do telefone, descreva.

**Resposta:** Coloque o item para o menu na base junto de Notas / Calendario / Perfil

---

❓ **P10** - **Data e hora**: o cartão passa a mostrar só quando a nota foi criada, sempre com data e hora ("22 de dez. de 2026 às 14:35"), no lugar da última alteração?

➡ Recomendação: sim, inclusive nas notas antigas. Não mostro "editada", porque fixar também conta como alteração e o aviso sairia errado.

**Resposta:** Siga a recomendação

---

❓ **P11** - **Prioridade**: a ordem é (1) botão +, data e hora e fixadas; (2) temas; (3) foto de perfil; (4) nome e logo?

➡ Recomendação: sim. Começa pelo que muda o uso diário. Nome e logo saem por último, junto com a nova versão publicada.

**Resposta:** Siga a recomendação

## Rodada 2

As respostas da P5 e da P9 abriram as três primeiras perguntas. As duas últimas fecham a definição.

❓ **P12** - **Aba Fixadas**: o menu da base fica Notas, Fixadas, Calendário e Perfil. Na aba Notas, saem os botões "Todas" e "Fixadas", que ficariam repetidos, e as fixadas continuam no topo da lista. A aba Fixadas tem a busca, mas não o botão +. Pode ser assim?

➡ Recomendação: sim. Cada coisa fica em um lugar só, e nada do que a web oferece se perde. O + fica só em Notas, porque uma nota nova não nasce fixada e sumiria da aba Fixadas ao ser guardada.

**Resposta:** Siga a recomendação

---

❓ **P13** - **Tons pastéis**: como eles entram?

- (a) os quatro temas coloridos da P5 já são feitos em tons pastéis;
- (b) os quatro ficam com cores vivas, e entram mais três pastéis: Menta, Pêssego e Azul-bebê;
- (c) cada um dos quatro ganha uma versão viva e uma pastel, oito no total.

➡ Recomendação: (b). Dá variedade real sem pares quase iguais. A lista fica com 13 opções: Sistema, Claro, Escuro, Preto, quatro vivas, três pastéis e dois papéis.

**Resposta:** B

---

❓ **P14** - **Tema quase preto**: ele se chama "Preto", com fundo quase preto e texto cinza-claro, e é escolhido à mão? "Sistema" continua usando o Escuro azulado de hoje à noite?

➡ Recomendação: sim. Assim ninguém tem a aparência trocada ao atualizar o app.

**Resposta:** Siga a recomendação

---

❓ **P15** - **Opção "Papel de carta"**: ela continua valendo para os outros temas. No Diário de papel, a pauta fica sempre ligada, e no Papel antigo, sempre desligada, com a opção desativada na tela e um aviso curto do motivo?

➡ Recomendação: sim. A pauta faz parte da aparência desses dois temas. Ao voltar para outro tema, vale a escolha anterior.

**Resposta:** Siga a recomendação

---

❓ **P16** - **Sucesso e limites**: a funcionalidade dá certo quando:

- começar uma nota leva um toque, de qualquer ponto da lista;
- toda nota mostra data e hora de criação;
- as fixadas ficam a um toque, de qualquer aba;
- o texto é legível em todos os temas (contraste mínimo de 4,5:1);
- atualizar da 0.1.0 não perde nenhuma nota nem configuração.

Ficam de fora: mudanças na web, foto no servidor, temas criados pela pessoa, letra manuscrita, ícone diferente por tema e fixar notas na tela inicial do telefone. Concorda?

➡ Recomendação: sim.

**Resposta:** Sim
