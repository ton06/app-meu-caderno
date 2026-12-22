# Plano da spec 01: notas do dia

- Spec: [spec.md](spec.md)
- Data: 2026-12-22

## Resumo

O botão entra no `floatingActionButton` do `Scaffold` que já existe. A aba Fixadas reaproveita a `TelaNotas`, com um parâmetro que mostra só as fixadas. O filtro sai do ViewModel, porque quem decide agora é a aba. A data usa o `criadaEm`, que já está no banco.

## Contexto técnico

- Kotlin, Jetpack Compose e Material 3, como no resto do app.
- Armazenamento: Room, sem mudança no banco.
- Testes: JUnit e Robolectric, em `app/src/test`.

## Checagem da constituição

| Princípio | Situação |
| --- | --- |
| 1. Nenhuma nota se perde | atende: nenhuma escrita muda |
| 2. Paridade com o Caderno web | atende: o filtro Fixadas da web vira aba; a data de criação no lugar da última alteração está decidida na funcionalidade (P10) |
| 3. Teste antes do código | atende |
| 4. Dependência nova só com justificativa | atende: nenhuma |
| 5. Segredos no armazenamento seguro | não se aplica |

## Decisões

- **Fixadas**: `TelaNotas(soFixadas = true)` filtra a lista já ordenada e buscada. Alternativa descartada: manter `Filtro` no ViewModel e trocá-lo ao mudar de aba, porque duas fontes de verdade poderiam discordar depois de recriar a tela.
- **Rolagem**: a `LazyColumn` guarda a posição pela chave do primeiro item visível, então um editor inserido no topo nasceria fora da tela. Ao abrir, a lista rola para o item 0.
- **Data**: `Datas.formatar` perde o parâmetro `agora`, que só servia à data relativa.

## Arquivos

- `dominio/Datas.kt`, `dominio/Lista.kt`, `dominio/Nota.kt`: alterar, data completa e saída do `Filtro`.
- `ui/NotasViewModel.kt`, `ui/TelaNotas.kt`, `ui/TelaPrincipal.kt`, `ui/Editor.kt`, `ui/CartaoNota.kt`, `ui/TelaCalendario.kt`: alterar.
- Testes: `dominio/DatasTest.kt`, `dominio/ListaTest.kt`, `ui/TelaNotasTest.kt`, `ui/BarraDeFormatacaoTest.kt`.

## Riscos

- O + cobrir o último cartão: a lista ganha folga embaixo na aba Notas.
