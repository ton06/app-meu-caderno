# Passagem: funcionalidade 002, Meu diário de pensamentos

- Data: 2026-12-22
- Branch: `002-diario-de-pensamentos/04-nome-e-logo`, a última de cinco empilhadas

## Objetivo

Transformar o app Caderno em um diário pessoal: nome, logo, temas, botão +, foto de perfil, aba Fixadas e data e hora nas notas. Definição em [funcionalidade.md](../../features/002-diario-de-pensamentos/funcionalidade.md).

## Estado

- Feito: as quatro specs, com testes, lint e build de release sem assinatura passando no computador. Os cinco PRs estão abertos.
- Em andamento: revisão e merge dos PRs, que são do dono.
- Não começado: teste num telefone e publicação da nova versão.

| Ordem | PR | Branch | Último commit da spec |
| --- | --- | --- | --- |
| 1 | [#14](https://github.com/ton06/app-meu-caderno/pull/14) | `funcionalidade` | `f9b3fc5` |
| 2 | [#15](https://github.com/ton06/app-meu-caderno/pull/15) | `01-notas-do-dia` | `0dd69d8` |
| 3 | [#16](https://github.com/ton06/app-meu-caderno/pull/16) | `02-temas` | `33d3820` |
| 4 | [#17](https://github.com/ton06/app-meu-caderno/pull/17) | `03-foto-de-perfil` | `983e44a` |
| 5 | [#18](https://github.com/ton06/app-meu-caderno/pull/18) | `04-nome-e-logo` | `3f81871`, mais o commit desta passagem |

## Decisões

- As do dono estão na [sabatina da funcionalidade](../../features/002-diario-de-pensamentos/sabatina.md); a logo escolhida foi a C.
- Os detalhes de cada spec foram decididos pelo agente, sem pergunta, e esperam a conferência do dono no `sabatina.md` de cada pasta em `features/002-diario-de-pensamentos/specs/`.
- O `applicationId`, o banco e a assinatura não mudam, para a atualização manter as notas.

## Arquivos que importam

- `app/src/main/java/io/github/ton06/caderno/ui/TelaPrincipal.kt`: abas, botão + e botão da conta; todas as specs, menos a 02, mexem nele.
- `app/src/main/java/io/github/ton06/caderno/ui/Tema.kt`: cores dos temas; `ContrasteTest` barra texto ilegível.
- `app/src/main/java/io/github/ton06/caderno/ui/FotoViewModel.kt`: preparo da foto de perfil.

## Próximos passos

1. Conferir o CI e revisar os PRs, na ordem da tabela.
2. Fazer o merge do #14. Se for por squash, como nos PRs anteriores, trazer a branch seguinte para a `main` antes do merge dela. O commit citado é sempre o da linha anterior da tabela:

   ```bash
   git fetch origin
   git rebase --onto origin/main f9b3fc5 002-diario-de-pensamentos/01-notas-do-dia
   git push --force-with-lease origin 002-diario-de-pensamentos/01-notas-do-dia
   gh pr edit 15 --base main
   ```

   Repetir com `0dd69d8` e a 02 (#16), `33d3820` e a 03 (#17), `983e44a` e a 04 (#18).
3. Publicar uma versão com uma tag `vX.Y.Z` na `main` e instalar o APK por cima da 0.1.0, sem desinstalar.
4. No telefone, conferir: as notas antigas continuam, o ícone e o nome, o seletor de fotos com uma foto tirada de lado, os ícones da barra de status no tema Preto e a leitura do Diário de papel.

## Armadilhas

- Desinstalar o app apaga as notas que estão só no aparelho.
- Sem o `rebase --onto`, o squash de um PR faz os seguintes repetirem mudanças e podem surgir conflitos.
- Os 2 testes contra um Memos real são pulados no computador; rodam no CI.
- Dois problemas anteriores a esta funcionalidade continuam abertos, sem issue: tocar em "Editar" em outra nota ou usar Ctrl+N com o editor aberto descarta o texto não guardado; e a tela Aparência diz "Fundo do página".
