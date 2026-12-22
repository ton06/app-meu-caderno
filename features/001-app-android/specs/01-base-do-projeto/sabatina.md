# Sabatina: spec 01, base do projeto

- Data de início: 2026-12-21
- Status: concluída

A funcionalidade e a constituição 1.1.0 já decidem a stack, o CI e o Tailscale. Ficam abertas só as decisões desta fatia.

## Decisões

- P1: `applicationId` `io.github.ton06.caderno`, nome visível "Caderno".
- P2: ícone adaptativo a partir do `icon.svg` da PWA.
- P3: build e testes em push para branches de spec (`NNN-*/**`) e em PR para a `main`; fumaça na tailnet só em `workflow_dispatch` e push para a `main`.
- P4: imagem de build por `Containerfile` versionado (JDK 21, versões do SDK fixadas), publicada no GitHub Container Registry.

## Rodada 1

❓ **P1** - **Identificador do app**: o `applicationId` (o nome do pacote, que não pode mudar depois de publicado) seria `io.github.ton06.caderno`, com o nome visível "Caderno"?

➡ Recomendação: sim. O prefixo `io.github.<usuário>` é o padrão para projetos sem domínio próprio e casa com o repositório.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Ícone**: o app usa como ícone adaptativo do Android o mesmo `home-lab/memos-web/icon.svg` da PWA?

➡ Recomendação: sim. A identidade fica igual à da web, e um ícone novo pode vir numa spec de aparência.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Gatilhos do CI**: o workflow de build e testes roda em todo push para branches de spec (`NNN-*/**`) e em todo PR para a `main`, e o job de fumaça na tailnet roda só por `workflow_dispatch` e no push para a `main`?

➡ Recomendação: sim. É o mesmo desenho do `validar.yml` do homelab, com o acesso à tailnet restrito ao que a constituição permite.

**Resposta:** Siga a recomendação

---

❓ **P4** - **Imagem do container de build**: a imagem seria construída a partir de um `Containerfile` versionado no repositório, com JDK 21 e as versões do Android SDK fixadas, e publicada no GitHub Container Registry (`ghcr.io/ton06/app-meu-caderno-build`) para o CI não precisar reconstruí-la a cada execução?

➡ Recomendação: sim. A imagem fica reproduzível, o CI fica rápido e você pode usar a mesma imagem no Bazzite.

**Resposta:** Siga a recomendação
