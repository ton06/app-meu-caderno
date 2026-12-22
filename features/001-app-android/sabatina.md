# Sabatina: funcionalidade 001, app Android do Caderno

- Data de início: 2026-12-21
- Status: concluída

Fatos levantados no `home-lab` antes das perguntas:

- **Servidor:** o Memos 26.11.3 roda no homelab. O Caderno web é servido pelo Caddy do homelab, com HTTPS pela CA interna do Caddy. O Caddy encaminha `/api/*` ao Memos e `/backgrounds/*` à API de fundos.
- **O que o Caderno web faz hoje:**
  - **Entrada:** login com usuário e senha, renovação da sessão e saída.
  - **Lista de notas:** filtros Todas e Fixadas, busca, carregar mais e estado vazio.
  - **Escrita:** criar e editar notas com uma barra de formatação Markdown (negrito, itálico, títulos de três tamanhos, listas com marcadores e numeradas, citação, código em linha, bloco de código, link e separador). Também permite fixar, desafixar e excluir com confirmação.
  - **Calendário:** visão mensal com as notas de cada dia.
  - **Perfil e conquistas:** nível de escritor, estrelas, sequências de escrita e de presença, e as próximas conquistas. A presença é contada por aparelho.
  - **Aparência:** tema claro ou escuro, papel pautado, e galeria compartilhada de planos de fundo para a página e para o editor, com envio de imagem.
  - **Outros:** atalhos de teclado e instalação como PWA.
- **Pedidos de ajuste** registrados em `home-lab/pedido_caderno.txt`:
  - juntar as duas telas;
  - reduzir o cabeçalho do editor;
  - trocar o texto "o que você quer guardar" por "no que você está pensando".

## Decisões

- P1: (a) banco local do app (Room/SQLite) funcionando sozinho, sem executar o binário do Memos; sincroniza com um Memos remoto quando houver um configurado.
- P2: um modelo único: o app sempre trabalha sobre o banco local; "selecionar um servidor" configura com qual Memos remoto ele sincroniza; offline e sincronização valem também no modo remoto.
- P3: conflito: vale a versão editada por último; a outra vira uma nota nova marcada "cópia em conflito".
- P4: paridade total na primeira versão, com três adaptações: atalhos só para teclado físico; sem instalação PWA; planos de fundo só quando o servidor oferece `/backgrounds`, guardados no aparelho para uso offline.
- P5: os três pedidos do `pedido_caderno.txt` entram no app desde o início (telas juntas, cabeçalho do editor menor, "No que você está pensando?").
- P6: entrada por usuário e senha ou por token de acesso do Memos; credencial no Keystore.
- P7: (b) importar o certificado da CA dentro do app; só o Caderno confia nela. Sem confiar nas CAs de usuário do sistema e sem `http://`.
- P8: APK assinado publicado nas Releases do GitHub deste repositório; sem Play Store.
- P9: o app mira a API do Memos 26.11.x e avisa quando o servidor for de outra versão.
- P10: um servidor ativo por vez; cada servidor tem seu espaço de notas no aparelho, mais um espaço "só no aparelho"; trocar de servidor troca o espaço.
- P11: ao configurar um servidor depois de usar só no aparelho, o app pergunta uma vez se envia as notas locais; recusar as mantém no espaço do aparelho.
- P12: sincroniza ao abrir, ao puxar a lista, depois de cada alteração com rede, quando a rede volta (WorkManager) e a cada 15 minutos; indicador de alterações pendentes.
- P13: exclusão offline contra edição remota: a edição vence, a nota volta com aviso.

## Rodada 1

❓ **P1** - **O que é o "servidor próprio no telefone"**: o pedido fala em escolher um servidor Memos ou iniciar um no próprio telefone, guardando as notas quando não houver conexão e sincronizando quando ela voltar. Opções:

- (a) **Banco local do app:** o app guarda tudo num banco no aparelho (Room/SQLite). Ele funciona sozinho, sem nenhum servidor, e sincroniza com um Memos remoto quando houver um configurado.
- (b) **Memos de verdade no telefone:** o app embute o binário do Memos e o executa no aparelho. Assim o servidor poderia ser acessado também por outros aparelhos da rede (o PC abrindo o Memos do celular). O custo: o Android restringe a execução de binários, o consumo de bateria é maior e o app precisa sincronizar Memos com Memos.
- (c) **Memos no telefone, sem sincronizar** com nenhum outro servidor.

➡️ Recomendação: (a) o banco local. Ele entrega o "funciona sem conexão e sincroniza depois" com muito menos risco. Escolha a (b) só se você precisa que outros aparelhos acessem o servidor que roda no celular.

**Resposta:** A

---

❓ **P2** - **Um modelo só para os dois modos**: o app sempre trabalharia sobre o banco local, e "selecionar um servidor" seria apenas configurar com qual Memos remoto ele sincroniza. Sem servidor configurado, ele funciona só no aparelho. Com servidor, funciona offline e sincroniza ao reconectar, inclusive no modo remoto. Pode ser assim?

➡️ Recomendação: sim. Um único caminho de dados é mais simples de testar, e o modo remoto também passa a sobreviver a quedas de rede, como acontece fora de casa.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Conflito na sincronização**: a mesma nota foi editada offline no telefone e, nesse meio tempo, também na web. Vale a versão editada por último, e a outra é preservada como uma nota nova marcada "cópia em conflito"?

➡️ Recomendação: sim. Nenhum texto se perde, como manda o princípio da constituição, e a resolução fica visível para você.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Paridade**: tudo o que está listado nos fatos acima entra na primeira versão do app? Os atalhos de teclado valeriam para teclado físico, e a instalação PWA não se aplica a um app nativo. Os planos de fundo só aparecem quando o servidor oferece `/backgrounds`, ou seja, no homelab, e ficam guardados no aparelho para uso offline.

➡️ Recomendação: sim, tudo na primeira versão, com essas três adaptações. O que não puder entrar vira uma decisão registrada, nunca uma omissão.

**Resposta:** Siga a recomendação

---

❓ **P5** - **Pedidos de ajuste do `pedido_caderno.txt`**: os três pedidos (juntar as telas, cabeçalho menor no editor e o texto "No que você está pensando?") entram no app desde o início?

➡️ Recomendação: sim. O app nasce com o layout pedido, e a web continua como está até uma spec do `home-lab` decidir o contrário.

**Resposta:** Siga a recomendação

---

❓ **P6** - **Entrada no servidor**: o app aceita usuário e senha, como a web faz hoje, e também um token de acesso do Memos, guardando a credencial no Keystore?

➡️ Recomendação: sim, as duas formas. Usuário e senha é o que você já usa. O token permite entrar sem digitar a senha e é revogável no Memos.

**Resposta:** Siga a recomendação

---

❓ **P7** - **HTTPS do homelab**: O Caderno do homelab usa a CA interna do Caddy, e desde o Android 7 os apps não confiam em CAs instaladas pelo usuário. Opções:

- (a) o app confia nas CAs de usuário (via `network_security_config`), e você instala a CA do Caddy no Android;
- (b) o app permite importar o certificado da CA dentro dele, e só ele confia nessa CA;
- (c) aceitar `http://` na rede local.

➡️ Recomendação: (b) importar a CA dentro do app, com a (a) como alternativa. A confiança fica restrita ao Caderno, sem afetar o resto do telefone, e a (c) fica de fora para a senha não trafegar em texto puro.

**Resposta:** B

---

❓ **P8** - **Distribuição**: o APK é assinado e publicado nas Releases do GitHub deste repositório, para instalação manual, sem Play Store?

➡️ Recomendação: sim. É o mais simples para uso pessoal, e a Play Store pode vir depois, se você quiser.

**Resposta:** Siga a recomendação

---

❓ **P9** - **Compatibilidade de versão**: o app mira a API do Memos 26.11.x, que é a do homelab, e avisa quando o servidor escolhido for de uma versão diferente?

➡️ Recomendação: sim. A API do Memos muda entre versões. Mirar a que você usa e avisar nas outras evita quebras silenciosas.

**Resposta:** Siga a recomendação

## Rodada 2

As respostas da rodada 1 abriram quatro perguntas sobre o banco local e a sincronização. Fato levantado: as notas do Caderno web são sempre `PRIVATE`, mostram as tags extraídas do texto e não têm anexos.

❓ **P10** - **Servidores e contas**: o app trabalha com um servidor ativo por vez, e cada servidor tem o seu próprio espaço de notas no aparelho, além de um espaço "só no aparelho" para quem não configurou nenhum servidor? Trocar de servidor troca o espaço, sem misturar notas.

➡ Recomendação: sim, um servidor ativo por vez e espaços separados. Misturar notas de dois servidores tornaria a sincronização ambígua.

**Resposta:** Siga a recomendação

---

❓ **P11** - **Do aparelho para um servidor**: quem começou só no aparelho e depois configura um servidor tem as notas locais enviadas a ele? O app perguntaria uma vez: "Enviar as N notas deste aparelho para <servidor>?".

➡ Recomendação: sim, com essa confirmação. Recusar mantém as notas no espaço só do aparelho, sem apagar nada.

**Resposta:** Siga a recomendação

---

❓ **P12** - **Quando sincronizar**: a sincronização roda ao abrir o app, ao puxar a lista para baixo, logo depois de cada alteração quando houver rede, quando a rede volta (via WorkManager, mesmo com o app fechado) e a cada 15 minutos em segundo plano?

➡ Recomendação: sim, todos esses gatilhos. Uma indicação discreta mostra quantas alterações ainda esperam envio.

**Resposta:** Siga a recomendação

---

❓ **P13** - **Excluir offline**: a nota foi excluída no telefone sem rede e, antes da sincronização, editada na web. O que vale?

➡ Recomendação: a edição vence e a nota volta para o telefone, com um aviso. Pelo princípio "nenhuma nota se perde", uma exclusão nunca apaga um texto que o aparelho ainda não viu.

**Resposta:** Siga a recomendação
