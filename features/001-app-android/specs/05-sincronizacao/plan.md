# Plano da spec 05: sincronização

- Spec: [spec.md](spec.md)

## Resumo

Um `Sincronizador` que compara o banco local com a lista do servidor, nota a nota, por uma tabela de decisão. Ele recebe a API como interface (`ApiDeNotas`), implementada pelo `ClienteMemos` e, nos testes, por um Memos falso em memória que imita os fatos conferidos. O WorkManager dispara a sincronização.

## Contexto técnico

- WorkManager 2.12.0 (`work-runtime-ktx`); `work-testing` só no teste.
- Teste de integração `MemosRealTest`, que roda quando `MEMOS_URL` existe. O CI sobe `neosmemo/memos:26.11.3` como contêiner de serviço, e o `scripts/gradle.sh` repassa `MEMOS_URL` e usa a rede do host.

## Checagem da constituição

- Princípio 1: nenhuma decisão descarta conteúdo; conflito gera cópia; a pendência só é limpa se a nota não mudou durante o envio (guarda por `atualizadaEm`); a escrita vinda do servidor também só acontece se a linha local não mudou.
- Princípio 3: a tabela de decisão nasce de testes, um por linha, mais o teste aleatório de 100 alterações (A1) e o de queda no meio (A4).
- Princípio 4: WorkManager e OkHttp, justificados abaixo. O OkHttp entrou na implementação, quando o teste contra o Memos real mostrou que o `PATCH` falhava no JVM.
- Princípio 5: o trabalho em segundo plano lê o token do cofre na hora; nada de segredo nos dados do WorkManager.

## Dependências novas

| Biblioteca | Resolve | Alternativa sem ela | Custo |
| --- | --- | --- | --- |
| WorkManager | rodar quando a rede volta com o app fechado, periódico de 15 min, respeitando bateria | `JobScheduler` à mão: mais código e casos de versão do Android | baixa; AndroidX |
| OkHttp | `PATCH` pelo mesmo código no aparelho e nos testes: o `HttpURLConnection` do JDK recusa `PATCH`, e o Memos não aceita `X-HTTP-Method-Override` (conferido: 501) | `HttpURLConnection` no aparelho e outro transporte só no teste, que deixaria o caminho de produção sem teste | média; biblioteca estável, atualização junto com as outras |
| `work-testing` (só teste) | executar o trabalho no teste | nenhum teste do trabalho | nenhum no APK |

## Decisões

Tabela de decisão por nota, com L = local, R = remota (`null` se não veio na lista), base = impressão guardada:

| L | R | Ação |
| --- | --- | --- |
| nunca enviada | ausente | criar no servidor (409 = já criada: obter e tratar como enviada) |
| nunca enviada | presente | já criada numa tentativa anterior: tratar como enviada com base = R |
| enviada, sem pendência | ausente | apagar local |
| enviada, sem pendência | mudou | trazer R |
| enviada, edição pendente | ausente | recriar no servidor com o mesmo id |
| enviada, edição pendente | igual à base | enviar L |
| enviada, edição pendente | mudou | conflito: mais recente vence, a outra vira cópia (conteúdos iguais: só marcar) |
| exclusão pendente | ausente | apagar local |
| exclusão pendente | igual à base | excluir no servidor e apagar local |
| exclusão pendente | mudou | trazer R, desfazer a exclusão, avisar |
| — | só no servidor | inserir local |

- Impressão: SHA-256 de `fixada + "\n" + conteúdo`.
- Datas do servidor em RFC 3339, lidas com `Instant.parse`.
- Um `Mutex` no processo impede duas sincronizações ao mesmo tempo; o WorkManager usa trabalho único (`KEEP`).

## Arquivos

- `sinc/ApiDeNotas.kt`, `sinc/Sincronizador.kt`, `sinc/Impressao.kt`, `sinc/Agendador.kt`, `sinc/TrabalhoDeSincronizacao.kt`
- Mudanças: `rede/ClienteMemos.kt` (notas), `dados/NotaDao.kt` (escritas com guarda), `dados/RepositorioDeNotas.kt` (avisa o agendador, move notas), `ui/` (indicador, puxar para atualizar, pergunta do envio), `.github/workflows/ci.yml`, `scripts/gradle.sh`
- Testes: `sinc/MemosFalso.kt`, `sinc/SincronizadorTest.kt`, `sinc/AleatorioTest.kt`, `sinc/MemosRealTest.kt`, `rede/ClienteNotasTest.kt`

## Riscos

- Relógio do aparelho errado afeta só a escolha de quem vence no conflito, nunca a perda (a outra versão vira cópia).
- Notas de outros clientes com tags ou formatos fora do subconjunto da web chegam como texto, sem perda.
