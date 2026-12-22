# Sabatina: spec 08, aparência

- Data de início: 2026-12-22
- Status: concluída

Respostas: o dono autorizou seguir as recomendações em todas as specs da funcionalidade 001 (2026-12-22).

Fatos lidos em `home-lab/caderno/backgrounds.py`:
- `GET /backgrounds/health` é público e responde `{"status":"ok"}`;
- as outras rotas exigem o mesmo `Bearer` do Memos, conferido em `/api/auth/me`, então o token pessoal do app serve;
- `GET /backgrounds/` lista `{"backgrounds":[{"id","name",...}]}`;
- `GET /backgrounds/{id}` devolve a imagem;
- `POST /backgrounds/` recebe a imagem crua com `X-File-Name`, aceita PNG, JPEG e WebP, com até 10 MB por imagem e 100 MB na galeria (413 acima disso);
- `DELETE /backgrounds/{id}` exclui da galeria compartilhada.

## Decisões

- P1: tema com três opções: Sistema (padrão), Claro e Escuro. A web só tem claro e escuro; seguir o sistema é o esperado no Android e não tira nada.
- P2: as cores do claro e do escuro vêm das variáveis de `memos-web/styles.css` (papel, cartão, tinta, verde ou azul de destaque, perigo).
- P3: "Papel de carta" desenha a pauta e a margem vermelha da web atrás do texto, nos cartões e no editor.
- P4: planos de fundo só com servidor ativo que responde ao `/backgrounds/health`. Cada aparelho escolhe o fundo geral e o do editor, como na web; a imagem escolhida fica guardada no aparelho e aparece sem rede.
- P5: tema e papel valem para o aparelho todo; a escolha de fundo é por servidor, porque cada servidor tem a sua galeria.
- P6: a tela "Aparência" abre pelo perfil.

## Rodada 1

❓ **P1** - **Tema**: só claro e escuro, como a web?

➡ Recomendação: acrescentar "Sistema" e usá-lo como padrão. No Android a pessoa espera que o app siga o modo escuro do telefone.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Cores**: Material You (cores do papel de parede do Android) ou as cores da web?

➡ Recomendação: as da web. O Caderno tem identidade própria, e a paridade pede que pareça o mesmo caderno.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Papel de carta**: no editor e nos cartões, como na web?

➡ Recomendação: sim, nos dois.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Fundo sem rede**: guardar só a escolhida ou a galeria toda?

➡ Recomendação: só as escolhidas (no máximo duas imagens por servidor). A galeria pode ter 100 MB.

**Resposta:** Siga a recomendação

---

❓ **P5** - **Escopo das escolhas**: tema e papel por servidor?

➡ Recomendação: tema e papel no aparelho todo; fundo por servidor.

**Resposta:** Siga a recomendação

---

❓ **P6** - **Onde fica a tela**: no cabeçalho ou no perfil?

➡ Recomendação: no perfil. O cabeçalho já tem as pendências e a conta.

**Resposta:** Siga a recomendação
