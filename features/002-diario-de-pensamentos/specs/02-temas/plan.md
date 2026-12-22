# Plano da spec 02: temas

- Spec: [spec.md](spec.md)
- Data: 2026-12-22

## Resumo

O enum `Tema` ganha os dez temas, com duas propriedades: se é escuro e o que faz com a pauta. As cores ficam num mapa por tema em `ui/Tema.kt`; os oito temas claros novos saem de uma função com oito cores cada. A tela troca os botões segmentados por amostras.

## Contexto técnico

- Kotlin, Jetpack Compose e Material 3, como no resto do app.
- Armazenamento: o `SharedPreferences` de aparência, com a mesma chave e o mesmo formato (o nome do enum).
- Testes: JUnit e Robolectric, em `app/src/test`.

## Checagem da constituição

| Princípio | Situação |
| --- | --- |
| 1. Nenhuma nota se perde | não se aplica |
| 2. Paridade com o Caderno web | atende: claro e escuro continuam, e os novos são acréscimo |
| 3. Teste antes do código | atende: regra da pauta, tema efetivo e contraste nascem de testes |
| 4. Dependência nova só com justificativa | atende: nenhuma; a serifa é a do Android |
| 5. Segredos no armazenamento seguro | não se aplica |

## Decisões

- **Pauta**: `Tema.pauta` é `true`, `false` ou nulo (vale a opção). A preferência gravada nunca muda por causa do tema, então o R6 sai de graça. Alternativa descartada: gravar a opção ao trocar de tema, porque perderia a escolha da pessoa.
- **Contraste**: um teste percorre os temas e os pares de texto e fundo que as telas usam. Alternativa descartada: conferir a olho.
- **Barra de status**: `enableEdgeToEdge` é chamado de novo quando o tema muda, com o modo do app.

## Arquivos

- `dominio/Aparencia.kt`, `ui/Tema.kt`, `ui/PapelDeCarta.kt`, `ui/TelaAparencia.kt`, `MainActivity.kt`: alterar.
- `dominio/TemaTest.kt`, `ui/ContrasteTest.kt`: criar. `ui/TelaAparenciaTest.kt`: alterar.

## Riscos

- Um par de cores fora da lista do teste ficar ilegível: conferir as telas em imagem em cada tema.
