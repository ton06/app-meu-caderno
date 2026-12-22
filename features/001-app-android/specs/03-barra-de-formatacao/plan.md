# Plano da spec 03: barra de formatação

- Spec: [spec.md](spec.md)

## Resumo

Porta direta do `applyFormatting` da web para uma função pura (`dominio/Formatacao.kt`) sobre texto e seleção; a barra e os atalhos só chamam essa função.

## Contexto técnico

- Sem dependência nova. Atalhos com `onPreviewKeyEvent` do Compose.

## Checagem da constituição

- Princípio 2: botões, limites e atalhos iguais aos da web.
- Princípio 3: cada formato nasce de um teste da função pura.
- Princípio 4: nenhuma dependência nova.

## Decisões

- `Formatacao.aplicar(formato, texto, inicio, fim, limite)` devolve a nova edição ou `null` quando passaria do limite.
- Os testes reproduzem casos da web, que usa índices UTF-16, iguais aos de `String` em Kotlin.
- O limite também vale para a digitação: o editor recusa a mudança que passa de 20.000 caracteres.

## Arquivos

- `dominio/Formatacao.kt`, `ui/BarraDeFormatacao.kt`, `ui/Atalhos.kt`; mudanças em `ui/Editor.kt`, `ui/NotasViewModel.kt`, `ui/TelaPrincipal.kt`.
- Testes: `dominio/FormatacaoTest.kt`, `ui/BarraDeFormatacaoTest.kt`.

## Riscos

- O teclado virtual também gera eventos de tecla em alguns aparelhos; os atalhos exigem Ctrl, exceto `/`, que só vale fora de campos de texto.
