# Plano da spec 02: notas no aparelho

- Spec: [spec.md](spec.md)

## Resumo

Banco Room com um repositório de notas por espaço; regras puras (Markdown, tags, datas, ordem e busca) em Kotlin sem Android, testadas em JUnit; tela única em Compose com lista e editor recolhido.

## Contexto técnico

- Room 2.8.5 com KSP 2.3.16; Lifecycle 2.11.1 (ViewModel no Compose); coroutines 1.11.0.
- Testes: JUnit nas regras puras; Robolectric 4.18.1 (SDK 35 no teste) para o banco e para a tela.

## Checagem da constituição

- Princípio 1: o repositório grava no banco antes de a tela mudar; a tela só lê o banco (fluxo do Room).
- Princípio 2: "Carregar mais" vira rolagem contínua (sabatina P3); o resto da lista da web está em R2 a R9.
- Princípio 3: Markdown, tags, datas, ordem, busca e repositório nascem de testes que falham.
- Princípio 4: dependências abaixo.
- Princípio 5: nada de segredo nesta spec.

## Dependências novas

| Biblioteca | Resolve | Alternativa sem ela | Custo |
| --- | --- | --- | --- |
| Room (runtime, ktx, compiler) + KSP | banco com consultas verificadas na compilação, fluxos reativos e migrações | `SQLiteOpenHelper` à mão: mais código de cursor e migração sem verificação | média; atualização junto com o AGP |
| Lifecycle ViewModel Compose | estado da tela que sobrevive a rotação | `rememberSaveable` com estado global: frágil | baixa; parte do AndroidX |
| Robolectric (só teste) | testar Room e Compose sem emulador no CI | testes instrumentados, que exigem emulador | média; só no teste |

## Decisões

- Regras puras no pacote `dominio` (sem `android.*`); banco no `dados`; telas no `ui`.
- Ids de nota são UUID gerados no aparelho, reutilizados como `memoId` no Memos (a API aceita id do cliente e responde "já existe" na repetição, o que torna o envio idempotente).
- Datas em milissegundos UTC; formatação no fuso do aparelho.
- A busca normaliza com `Normalizer` (NFD sem marcas) e `lowercase(pt-BR)`.
- O relógio é injetado (`() -> Long`) para os testes.

## Arquivos

- `app/src/main/java/io/github/ton06/caderno/dominio/`: `Nota.kt`, `Markdown.kt`, `Tags.kt`, `Datas.kt`, `Lista.kt`
- `app/src/main/java/io/github/ton06/caderno/dados/`: `NotaEntidade.kt`, `NotaDao.kt`, `BancoCaderno.kt`, `RepositorioDeNotas.kt`
- `app/src/main/java/io/github/ton06/caderno/ui/`: `NotasViewModel.kt`, `TelaNotas.kt`, `CartaoNota.kt`, `Editor.kt`, `TextoMarkdown.kt`
- Testes em `app/src/test/java/io/github/ton06/caderno/` espelhando os pacotes.

## Riscos

- KSP com o Kotlin embutido do AGP 9: conferir no primeiro build.
- Robolectric pode não ter a API 37: os testes rodam com `sdk = 35`.
