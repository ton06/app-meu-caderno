# Constituição do app-meu-caderno

- Versão: 1.1.0
- Ratificada em: 2026-12-21
- Última emenda: 2026-12-21

App Android nativo do Caderno, o cliente de notas sobre o Memos do homelab. Decisões de origem: [sabatina da constituição](sabatinas/2026-12-21-constituicao.md).

## Stack

- Kotlin, Jetpack Compose e Material 3.
- `minSdk` 26 (Android 8); `targetSdk` na versão estável mais recente do Android.

## Princípios

### 1. Nenhuma nota se perde

Grave toda nota no aparelho antes de qualquer envio. Falha de rede, erro do servidor ou conflito de sincronização nunca descartam conteúdo: na dúvida, guarde as duas versões.

Motivo: o Caderno é onde se escreve o que não se quer esquecer; perder uma nota é a pior falha possível.

### 2. Paridade com o Caderno web

O app oferece tudo o que o Caderno web (`home-lab/memos-web/`) oferece. Uma funcionalidade da web só fica de fora com uma decisão registrada na funcionalidade ou na spec, com o motivo.

Motivo: o app substitui a página web no celular; não pode ser um passo atrás.

### 3. Teste antes do código

Regra de negócio, sincronização, resolução de conflitos e gamificação nascem de um teste que falha. Interface pode ser testada depois, mas antes do merge.

Motivo: sincronização offline falha em casos raros, que só aparecem em teste.

### 4. Dependência nova só com justificativa

Toda biblioteca nova é justificada no `plan.md` da spec: o que ela resolve, a alternativa sem ela e o custo de manutenção.

Motivo: cada dependência aumenta o APK, a superfície de ataque e o trabalho de atualização.

### 5. Segredos só no armazenamento seguro do Android

Token, senha e certificados importados ficam no Android Keystore (ou em armazenamento cifrado por uma chave dele). Nunca em log, em texto puro, em backup do Android nem em mensagem de erro.

Motivo: o aparelho pode ser perdido, e logs vazam.

## Portões de qualidade

Um PR só é aceito quando:

- o CI passa: testes de unidade, lint e `assembleDebug`;
- os testes da regra de negócio tocada pelo PR existem e passam;
- o merge é feito pelo dono do repositório.

## CI

- Roda em `ubuntu-latest`, no workflow do próprio repositório. Nada de runner self-hosted: o repositório é público, e um runner na casa executaria código de PRs de forks.
- O build e os testes rodam no mesmo container usado localmente (veja "Ambiente de build").
- Os testes de sincronização usam um Memos 26.11.3 criado dentro do job. O CI nunca escreve no Memos real.
- **Tailscale:** só o teste de fumaça entra na tailnet. O teste é somente leitura e confere, contra o Caderno do homelab, a CA do Caddy, a versão da API e a rota `/backgrounds`. A entrada é por OIDC (`tailscale/github-action`, variáveis do repositório), com uma tag dedicada do Tailscale, cuja ACL alcança só o endereço HTTPS do Caderno. Esse job roda manualmente ou no merge para a `main`, nunca em PR. O trust credential é restrito à branch `main` deste repositório.

## Ambiente de build

O build roda dentro de um container `podman` com JDK e Android SDK, chamado por um script do repositório. O mesmo container roda no CI, para que o resultado local e o do CI sejam iguais. O Android Studio é opcional.

## Repositórios do sistema

| Nome curto | Papel | URL |
| --- | --- | --- |
| app | app Android do Caderno (este repositório) | https://github.com/ton06/app-meu-caderno |
| home-lab | infraestrutura: Memos, Caderno web, API de fundos, Caddy | https://github.com/ton06/home-lab |

O nome curto é o identificador usado na coluna Repositório dos índices de specs.

## Governança

- Quem pode emendar: o dono do repositório.
- Como: PR alterando este arquivo, com a versão e o histórico atualizados.

## Histórico

- 1.0.0 (2026-12-21): versão inicial.
- 1.1.0 (2026-12-21): seção CI. O CI passa do runner self-hosted do homelab para o `ubuntu-latest` com Tailscale por OIDC, restrito a um teste de fumaça somente leitura ([sabatina, rodada 2](sabatinas/2026-12-21-constituicao.md)).
