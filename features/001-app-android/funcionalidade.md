# Funcionalidade 001: app Android do Caderno

- Repositório canônico: app
- Status: concluída
- Criada em: 2026-12-21

Decisões de origem: [sabatina](sabatina.md). Constituição: [docs/constituicao.md](../../docs/constituicao.md).

## Problema

Hoje o Caderno existe só como página web (`home-lab/memos-web/`, servida pelo Caddy do homelab). Para usá-la, o telefone precisa estar na rede do homelab e ter a CA do Caddy instalada. Quando a conexão cai, a página não guarda nada: o que se escreve sem rede se perde ou nem pode ser escrito.

## Quem usa

- Quem escreve no Caderno pelo celular, em casa ou fora dela, com ou sem conexão. Isso inclui quem fez os pedidos de ajuste registrados em `home-lab/pedido_caderno.txt`.

## Histórias de usuário

- **H1** (prioridade 1): como quem escreve, quero criar, editar, fixar e excluir notas mesmo sem conexão, para nunca perder o que escrevi.
- **H2** (prioridade 1): como quem escreve, quero usar o app só no aparelho, sem configurar servidor nenhum, para começar a escrever na hora.
- **H3** (prioridade 2): como quem escreve, quero escolher um servidor Memos e entrar com usuário e senha ou com um token, para que as notas sincronizem sozinhas com o servidor.
- **H4** (prioridade 2): como quem já usa o Caderno web, quero no app tudo o que a página oferece, para não sentir falta de nada:
  - lista com os filtros Todas e Fixadas, busca e carregar mais;
  - escrita com barra de formatação Markdown e tags;
  - calendário mensal;
  - perfil e conquistas;
  - temas, papel pautado e planos de fundo;
  - atalhos de teclado.
- **H5** (prioridade 2): como quem usa o homelab, quero importar a CA do Caddy dentro do app, para usar o HTTPS do homelab sem mexer nas configurações do Android.
- **H6** (prioridade 3): como quem fez os pedidos de ajuste, quero as telas juntas, o cabeçalho do editor menor e a frase "No que você está pensando?", para ter mais espaço de folha.
- **H7** (prioridade 3): como quem usa o app, quero instalar e atualizar pelo APK das Releases do GitHub.

## Critérios de sucesso

- **C1**: zero notas perdidas em um teste de 100 alterações offline seguidas de sincronização, incluindo conflitos e exclusões contra edições remotas.
- **C2**: uma nota criada offline aparece no Caderno web em até 1 minuto depois de a rede voltar, com o app aberto.
- **C3**: todas as funções da lista de paridade de H4 estão presentes. As que ficaram de fora têm a decisão registrada.
- **C4**: o app abre e mostra as notas em até 2 segundos, sem rede.

## Regras decididas

- O app sempre trabalha sobre o banco local e sincroniza com um único servidor ativo. Cada servidor tem o seu espaço de notas, e existe também um espaço "só no aparelho".
- Ao configurar um servidor depois de usar só o aparelho, o app pergunta uma vez se deve enviar as notas locais.
- **Conflitos:**
  - Duas edições da mesma nota: vale a mais recente, e a outra vira uma nota nova marcada "cópia em conflito".
  - Exclusão offline contra edição remota: a edição vence e a nota volta, com um aviso.
- **Quando sincroniza:**
  - ao abrir o app e ao puxar a lista;
  - depois de cada alteração, se houver rede;
  - quando a rede volta, mesmo com o app fechado;
  - a cada 15 minutos.

  Um indicador mostra as alterações pendentes.
- A API alvo é a do Memos 26.11.x. Com outra versão de servidor, o app avisa.
- Os planos de fundo só aparecem quando o servidor oferece `/backgrounds` e ficam guardados no aparelho para uso offline. Os atalhos valem para teclado físico.

## Fora do escopo

- Executar o binário do Memos no telefone.
- Play Store.
- `http://` e confiança nas CAs de usuário do Android.
- Mais de um servidor ativo ao mesmo tempo.
- Anexos (a web também não tem).

## Specs

| Spec | Repositório | Status | Depende de | Link |
| --- | --- | --- | --- | --- |
| 01-base-do-projeto (H7) | app | concluída | | [PR #1](https://github.com/ton06/app-meu-caderno/pull/1) |
| 02-notas-no-aparelho (H1, H2, H6) | app | concluída | 01 | [PR #2](https://github.com/ton06/app-meu-caderno/pull/2) |
| 03-barra-de-formatacao (H4) | app | concluída | 02 | [PR #3](https://github.com/ton06/app-meu-caderno/pull/3) |
| 04-servidor-e-entrada (H3, H5) | app | concluída | 02 | [PR #4](https://github.com/ton06/app-meu-caderno/pull/4) |
| 05-sincronizacao (H1, H3) | app | concluída | 04 | [PR #5](https://github.com/ton06/app-meu-caderno/pull/5) |
| 06-calendario (H4) | app | concluída | 02 | [PR #6](https://github.com/ton06/app-meu-caderno/pull/6) |
| 07-perfil-e-conquistas (H4) | app | concluída | 02 | [PR #7](https://github.com/ton06/app-meu-caderno/pull/7) |
| 08-aparencia (H4) | app | concluída | 04 | [PR #8](https://github.com/ton06/app-meu-caderno/pull/8) |
| 09-publicacao (H7) | app | concluída | 01 | [PR #9](https://github.com/ton06/app-meu-caderno/pull/9) |

O que cada spec entrega:

- **01**: projeto Gradle/Compose; container de build com script; workflow de CI no `ubuntu-latest` (testes, lint, `assembleDebug`); job de fumaça na tailnet (uma tag dedicada do Tailscale), somente leitura; assistente para criar a tag, a ACL e o trust OIDC no console do Tailscale; app abrindo uma tela vazia.
- **02**: banco local e espaço "só no aparelho"; lista com os filtros Todas e Fixadas, busca e tags; criar, editar, fixar e excluir; Markdown renderizado; layout pedido (H6).
- **03**: barra de formatação completa e atalhos de teclado físico.
- **04**: escolha de servidor; importação da CA; entrada com senha ou token; Keystore; aviso de versão; espaços por servidor.
- **05**: fila de envio, puxar e empurrar, conflitos, gatilhos, indicador de pendências, envio das notas locais; testes contra um Memos 26.11.3 no CI.
- **06**: calendário mensal com as notas de cada dia.
- **07**: nível, estrelas, sequências e presença por aparelho, com a mesma lógica de `home-lab/memos-web/gamification.js`.
- **08**: temas, papel pautado e planos de fundo, com cache offline e envio de imagem.
- **09**: APK assinado publicado nas Releases pelo CI.

Nenhuma spec é do `home-lab`: o app usa as mesmas rotas `/api` e `/backgrounds` que a web já usa, e a configuração do Tailscale fica no console, não no git.
