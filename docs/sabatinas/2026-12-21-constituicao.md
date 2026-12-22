# Sabatina: constituição do app-meu-caderno

- Data de início: 2026-12-21
- Status: concluída

Fatos levantados antes das perguntas:

- O repositório está vazio: só tem `LICENSE`, o `apm.yml` e o pacote `apm-base` instalado.
- O Caderno web atual fica em `home-lab/memos-web/`. É uma PWA em JavaScript puro que conversa com o Memos 26.11.3 pela API REST em `/api` (a API v1 foi removida nesta versão; conferido em 2026-12-21 com o container oficial) e com a API de fundos do homelab em `/backgrounds`.
- Esta máquina (Bazzite) não tem JDK, Android SDK, Gradle nem `adb`. O `podman` está disponível.

## Decisões

- P1: Kotlin, Jetpack Compose e Material 3; `minSdk` 26; `targetSdk` na versão estável mais recente.
- P2: cinco princípios: nenhuma nota se perde; paridade com o Caderno web; teste antes do código para regra de negócio, sincronização e gamificação; dependência nova só com justificativa; segredos só no armazenamento seguro do Android.
- P3: todo PR passa por CI (testes de unidade, lint e `assembleDebug`) e o merge é seu. O CI roda no homelab, no runner self-hosted do homelab, como os workflows do `home-lab`.
- P4: build dentro de um container `podman` com JDK e Android SDK, chamado por um script do repositório; o mesmo container serve ao CI.
- P5: repositórios do sistema: `app` (este) e `home-lab` (infraestrutura, Memos, Caderno web, API de fundos).
- P6 (substitui o local de execução da P3): o CI roda em `ubuntu-latest`, no workflow do próprio app, entrando na tailnet pelo Tailscale com OIDC, como o homelab fazia antes; sem runner self-hosted nem spec no `home-lab`.
- P7: testes de sincronização contra um container do Memos 26.11.3 criado no próprio job; a tailnet só para um teste de fumaça somente leitura contra o Caderno do homelab (CA, versão da API, `/backgrounds`), manual ou no merge para a `main`, nunca em PR.
- P8: identidade própria na tailnet: uma tag dedicada do Tailscale, ACL só para o endereço HTTPS do Caderno, trust credential OIDC restrito à branch `main` deste repositório; criados pelo dono no console do Tailscale, com um assistente gerado por `criar-assistente-manual`.

## Rodada 1

❓ **P1** - **Stack**: o app deve ser escrito em Kotlin, com Jetpack Compose e Material 3, `minSdk` 26 (Android 8) e `targetSdk` na versão estável mais recente?

➡️ Recomendação: sim. É o caminho nativo padrão do Android hoje, e o `minSdk` 26 cobre praticamente todos os aparelhos em uso, sem exigir código de compatibilidade antigo.

**Resposta:** Siga a recomendação

---

❓ **P2** - **Princípios**: estes cinco servem como princípios da constituição?

1. **Nenhuma nota se perde.** Toda nota é gravada no aparelho antes de qualquer envio. Falha de rede ou conflito nunca descarta conteúdo.
2. **Paridade com o Caderno web.** Nenhuma funcionalidade da página web pode faltar no app sem uma decisão registrada.
3. **Teste antes do código** para regra de negócio, sincronização e gamificação.
4. **Dependência nova só com justificativa** registrada no plano da spec.
5. **Segredos só no armazenamento seguro do Android.** Token e senha ficam no Keystore, nunca em log nem em texto puro.

➡️ Recomendação: sim, esses cinco.

**Resposta:** Siga a recomendação

---

❓ **P3** - **Portões de qualidade**: todo PR deve passar por um CI no GitHub Actions com testes de unidade, lint e `assembleDebug`, e o merge é feito por você?

➡️ Recomendação: sim. O homelab já trabalha com CI e com o merge feito pelo dono, então o app segue o mesmo modelo.

**Resposta:** Siga a recomendação, o deve CI roda no homelab via tailscale.

---

❓ **P4** - **Ambiente de build nesta máquina**: o Bazzite não tem JDK nem Android SDK. Opções:

- (a) compilar dentro de um container `podman` com JDK e Android SDK, chamado por um script do repositório;
- (b) instalar o JDK e o Android SDK no seu usuário, em `~/Android`;
- (c) compilar só no CI.

➡️ Recomendação: (a) o container. O sistema imutável continua limpo, o build fica reproduzível e o mesmo container pode servir ao CI. O Android Studio continua opcional para quem quiser.

**Resposta:** Siga a recomendação

---

❓ **P5** - **Repositórios do sistema**: a constituição deve listar dois repositórios?

- `app`: este repositório, com o app Android, em https://github.com/ton06/app-meu-caderno;
- `home-lab`: a infraestrutura, com o Memos, o Caderno web e a API de fundos, em https://github.com/ton06/home-lab.

➡️ Recomendação: sim, esses dois. Qualquer mudança no servidor (por exemplo, uma rota nova no Caddy) vira uma spec do `home-lab`.

**Resposta:** Siga a recomendação

## Rodada 2: emenda sobre o runner do CI

Pedido: escrever o runner do CI no próprio workflow do app, com a mesma configuração de Tailscale do homelab, em vez de uma spec no `home-lab` para registrar um runner self-hosted.

Fatos levantados:

- **Como era a configuração de Tailscale do homelab:** o job rodava em `ubuntu-latest` e entrava na tailnet com `tailscale/github-action@v4`, usando OIDC federado (variáveis do repositório) e a tag a tag de deploy do homelab. Esse caminho está desativado desde o commit `61c1f0d`. O README do homelab diz que o trust credential e a regra a tag de deploy do homelab "ficaram sem uso e podem ser removidos".
- **Onde ela é configurada:** no console do Tailscale, não no git. O trust credential do OIDC vale para um repositório específico, então o `app-meu-caderno` precisa de um trust próprio ou de um que o inclua.
- **Visibilidade:** o `app-meu-caderno` é **público** e o `home-lab` é privado. Em repositório público, os minutos do `ubuntu-latest` são gratuitos, e a imagem já traz JDK e Android SDK.
- **Runner self-hosted em repositório público:** o GitHub desaconselha. Um PR de fork executaria código no servidor do homelab.

❓ **P6** - **Onde o CI roda**: com a emenda, o CI passaria para o `ubuntu-latest` do próprio workflow, entrando na tailnet pelo Tailscale com OIDC, como o homelab fazia. A spec do `home-lab` para registrar um runner deixaria de existir.

➡ Recomendação: sim. No repositório público isso é mais seguro que um runner self-hosted, não custa minutos e não exige mudança no `home-lab`.

**Resposta:** Siga a recomendação

---

❓ **P7** - **Para que o CI entra na tailnet**: os testes de sincronização podem rodar contra um container do Memos 26.11.3 criado dentro do próprio job, sem tocar nas suas notas reais. A tailnet ficaria só para um teste de fumaça somente leitura contra o Caderno do homelab. Esse teste confere a CA do Caddy, a versão da API e a rota `/backgrounds`, e roda manualmente ou no merge para a `main`, nunca em PR.

➡ Recomendação: sim. O CI nunca escreve no Memos de verdade, e a tailnet só é usada quando precisa.

**Resposta:** Siga a recomendação

---

❓ **P8** - **Identidade na tailnet**: em vez de reaproveitar a tag de deploy do homelab, que tinha acesso ao deploy, o app usaria uma tag nova e dedicada do Tailscale. A ACL dela alcançaria só o endereço HTTPS do Caderno, com um trust credential OIDC restrito à branch `main` deste repositório. Quem cria isso no console do Tailscale é você; eu gero um assistente passo a passo com a skill `criar-assistente-manual`.

➡ Recomendação: sim, uma tag nova com privilégio mínimo. O acesso de deploy não deve ficar ao alcance de um repositório público.

**Resposta:** Siga a recomendação
