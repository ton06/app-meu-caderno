# Sabatina: spec 03, barra de formatação

- Data de início: 2026-12-22
- Status: concluída

Respostas: o dono autorizou seguir as recomendações em todas as specs da funcionalidade 001 (2026-12-22).

## Decisões

- P1: os mesmos 12 botões da web, na mesma ordem, com os mesmos nomes acessíveis, e o mesmo comportamento de alternância (aplicar de novo remove).
- P2: a barra começa recolhida e abre por um botão "Aa" no cabeçalho do editor, como na web; o cabeçalho continua numa linha.
- P3: limite de 20.000 caracteres por nota, como o `maxlength` da web, com o mesmo aviso.
- P4: atalhos só com teclado físico: `/` foca a busca, Ctrl+N abre uma nota nova, Ctrl+B e Ctrl+I formatam no editor. Ctrl+Enter guarda (adição pequena, que não existe na web, útil com teclado físico).

## Rodada 1

❓ **P1** - **Botões**: copiar exatamente a barra da web?

➡ Recomendação: sim, inclusive a alternância. A pessoa que usa os dois não precisa reaprender.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Barra aberta ou recolhida**: no celular, a barra ocupa espaço de folha. Começa recolhida?

➡ Recomendação: recolhida, aberta por "Aa", como na web. Atende ao pedido de cabeçalho menor.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Limite de tamanho**: manter os 20.000 caracteres da web?

➡ Recomendação: sim. Uma nota maior que isso no app não caberia no editor da web.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Atalhos**: além dos da web, incluir Ctrl+Enter para guardar?

➡ Recomendação: sim. Não tira nada da web e é o atalho esperado em editores com teclado físico.

**Resposta:** Siga a recomendação
