# Tarefas da spec 05: sincronização

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

## Cliente

- [x] T01 (R1, R2, R4) Testes e implementação das chamadas de notas do cliente — `rede/ClienteNotasTest.kt`, `rede/ClienteMemos.kt`

## Motor

- [x] T02 (R1 a R5) Memos falso em memória com os fatos conferidos — `sinc/MemosFalso.kt`
- [x] T03 (R1 a R5, A2, A3) Testes da tabela de decisão, um por linha — `sinc/SincronizadorTest.kt`
- [x] T04 (R6, A4) Teste de queda de rede no meio — `sinc/SincronizadorTest.kt`
- [x] T05 (A1) Teste aleatório de 100 alterações nas duas pontas — `sinc/AleatorioTest.kt`
- [x] T06 (R1 a R6) Implementação do motor e das escritas com guarda — `sinc/`, `dados/NotaDao.kt`

## Gatilhos e tela

- [x] T07 (R7) WorkManager: trabalho único com rede, periódico de 15 min, gatilhos do repositório e da tela — `sinc/Agendador.kt`, `sinc/TrabalhoDeSincronizacao.kt`
- [x] T08 (R8) Indicador de pendências e puxar para atualizar — `ui/`
- [x] T09 (R9, A6) Pergunta única do envio das notas do aparelho; teste — `ui/`, `dados/RepositorioDeNotas.kt`

## Integração

- [x] T10 (A5) Teste contra Memos real e contêiner de serviço no CI — `sinc/MemosRealTest.kt`, `.github/workflows/ci.yml`, `scripts/gradle.sh`
- [x] T11 Rodar `testDebugUnitTest lintDebug assembleDebug`, local e com Memos real

## Revisão 2026-12-22

Veredito: pronta, depois de um ajuste. Eixo da spec: R1 a R9 e A1 a A6 cobertos.
- A tabela de decisão tem um teste por linha.
- O teste aleatório roda 20 sementes de 100 alterações nas duas pontas, com o invariante de C1.
- Três testes de queda e de escrita durante o envio.
- O teste contra o Memos 26.11.3 real roda local e no CI.

Ajuste: o teste contra o Memos real mostrou que o `HttpURLConnection` do JDK recusa `PATCH`; o transporte passou para o OkHttp, justificado no `plan.md`.

Eixo de padrões: nenhuma escrita local sem guarda; mensagens de erro fixas; o trabalho em segundo plano lê o token do cofre na hora.
