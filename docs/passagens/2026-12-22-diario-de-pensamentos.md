# Passagem: funcionalidade 002, Meu diário de pensamentos

- Data: 2026-12-22, atualizada em 2026-12-23
- Branch: `002-diario-de-pensamentos/integracao`

## Objetivo

Transformar o app Caderno em um diário pessoal: nome, logo, temas, botão +, foto de perfil, aba Fixadas e data e hora nas notas. Definição em [funcionalidade.md](../../features/002-diario-de-pensamentos/funcionalidade.md).

## Estado

- Feito: as quatro specs, com testes, lint e build de release sem assinatura passando. Os PRs #14 a #18 foram mesclados, mas só o #14 (a definição) entrou na `main`: os outros tinham como base a branch anterior.
- Em andamento: o PR da branch `integracao`, que leva as quatro specs à `main`. O merge é do dono.
- Não começado: teste num telefone e publicação da nova versão.

## Decisões

- As do dono estão na [sabatina da funcionalidade](../../features/002-diario-de-pensamentos/sabatina.md); a logo escolhida foi a C.
- Os detalhes de cada spec foram decididos pelo agente, sem pergunta, e esperam a conferência do dono no `sabatina.md` de cada pasta em `features/002-diario-de-pensamentos/specs/`.
- O `applicationId`, o banco e a assinatura não mudam, para a atualização manter as notas.

## Arquivos que importam

- `app/src/main/java/io/github/ton06/caderno/ui/TelaPrincipal.kt`: abas, botão + e botão da conta; todas as specs, menos a 02, mexem nele.
- `app/src/main/java/io/github/ton06/caderno/ui/Tema.kt`: cores dos temas; `ContrasteTest` barra texto ilegível.
- `app/src/main/java/io/github/ton06/caderno/ui/FotoViewModel.kt`: preparo da foto de perfil.

## Próximos passos

1. Fazer o merge do PR da branch `integracao` na `main`.
2. Apagar as branches antigas `002-diario-de-pensamentos/*`, já contidas nele.
3. Publicar uma versão com uma tag `vX.Y.Z` na `main` e instalar o APK por cima da 0.1.0, sem desinstalar.
4. No telefone, conferir: as notas antigas continuam, o ícone e o nome, o seletor de fotos com uma foto tirada de lado, os ícones da barra de status no tema Preto e a leitura do Diário de papel.

## Armadilhas

- Desinstalar o app apaga as notas que estão só no aparelho.
- PR empilhado, com base em outra branch, não chega à `main` no merge. Antes de cada merge, conferir a base do PR.
- Os 2 testes contra um Memos real são pulados no computador; rodam no CI.
- Dois problemas anteriores a esta funcionalidade continuam abertos, sem issue: tocar em "Editar" em outra nota ou usar Ctrl+N com o editor aberto descarta o texto não guardado; e a tela Aparência diz "Fundo do página".
