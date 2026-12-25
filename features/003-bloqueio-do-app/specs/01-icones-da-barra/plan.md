# Plano da spec 01: ícones da barra

- Spec: [spec.md](spec.md)
- Data: 2026-12-24

## Resumo

Oito desenhos vetoriais entram em `res/drawable`: contorno e preenchido para cada aba. O enum `Aba` troca o caractere pelos dois recursos, e `NavigationBarItem` mostra um `Icon` conforme a seleção. As cores continuam sendo as padrão do Material 3. Nenhuma biblioteca entra.

## Contexto técnico

- Kotlin, Jetpack Compose e Material 3 1.5.0 (BOM 2026.12.00).
- Armazenamento: não é tocado.
- Testes: JUnit, Robolectric e Compose UI Test, em `app/src/test`.

## Checagem da constituição

| Princípio | Situação |
| --- | --- |
| 1. Nenhuma nota se perde | atende: nenhum dado é tocado |
| 2. Paridade com o Caderno web | atende: a mudança é só de apresentação e não retira nada, como registra a funcionalidade |
| 3. Teste antes do código | atende: o teste da barra vem antes da troca |
| 4. Dependência nova só com justificativa | atende: nenhuma |
| 5. Segredos no armazenamento seguro | não se aplica |

## Decisões

Todas são **assumidas**: recomendações da arquitetura, sem resposta do usuário.

- **D1 (assumida), origem dos ícones**: copiar para `res/drawable` os XML do Material Symbols Outlined, do Google, em 24dp e peso padrão.
  - Alternativa descartada: desenho próprio, porque alcançar o mesmo traço em oito desenhos dá mais trabalho e mais risco de repetir o defeito atual.
  - Alternativa descartada: a biblioteca `material-icons-extended`, porque seria dependência nova e a [documentação do Android](https://developer.android.com/develop/ui/compose/graphics/images/material) diz que ela não é mais mantida nem recomendada, e orienta baixar o XML.
- **D2 (assumida), licença**: os ícones são [Apache 2.0](https://github.com/google/material-design-icons#license), e o Google dispensa atribuição na tela do app. Cada XML leva um comentário com origem e licença. Alternativa descartada: tela de créditos, porque ninguém pediu.
- **D3 (assumida), desenhos**: `edit_square`, `keep`, `calendar_today` e `person`. Foram comparados em imagem, em contorno e preenchidos, a 24 px. Alternativas descartadas: `edit_note`, que quase não muda preenchido, e `calendar_month`, cujos pontos ficam miúdos nesse tamanho.
- **D4 (assumida), seleção**: dois recursos por aba, escolhidos no código. Alternativa descartada: depender só da pílula do Material, porque o contraste dela com a barra é de 1,03:1 a 1,39:1.
- **D5 (assumida), cores**: manter `NavigationBarItemDefaults`. O ícone escolhido usa `onSecondaryContainer` sobre `secondaryContainer`; os demais, `onSurfaceVariant` sobre `surfaceContainer`. A barra é opaca, então o fundo de página não interfere. Alternativa descartada: cores próprias da barra, porque as atuais já atendem.
- **D6 (assumida), leitor de tela**: `contentDescription = null` no ícone. O `NavigationBarItem` já apaga a semântica do ícone quando há rótulo. Alternativa descartada: descrever o ícone, porque o rótulo já diz o destino.
- **D7 (assumida), conferência em todos os temas**: em duas camadas.
  1. `ContrasteTest` já cobra 4,5:1 dos dois pares de cores do ícone, sob os nomes "conta" e "apoio/menu". Basta renomeá-los para deixar claro que também cobrem a barra.
  2. O teste novo desenha a barra e confere, em cada tema, que ela usa mesmo esses pares, e que a forma do ícone muda com a seleção.
  - Alternativa descartada: só a camada 1, porque ela não perceberia um ícone pintado com outra cor, como o emoji de hoje.
  - Alternativa descartada: comparação com imagens de referência, porque pediria biblioteca nova e arquivos para manter.

Contraste calculado a partir de `Tema.kt`. "Sistema" usa Claro ou Escuro.

| Tema | Escolhido | Não escolhido |
| --- | --- | --- |
| Claro | 9,34 | 5,11 |
| Escuro | 9,64 | 7,83 |
| Preto | 10,46 | 7,81 |
| Rosa | 11,58 | 6,48 |
| Lavanda | 11,27 | 5,83 |
| Oceano | 10,82 | 5,73 |
| Pôr do sol | 10,77 | 5,94 |
| Menta | 10,84 | 5,23 |
| Pêssego | 10,46 | 5,12 |
| Azul-bebê | 11,27 | 5,13 |
| Diário de papel | 11,13 | 5,37 |
| Papel antigo | 9,39 | 5,48 |

## Arquivos

- `app/src/main/res/drawable/`: criar oito arquivos, a partir de `https://fonts.gstatic.com/s/i/short-term/release/materialsymbolsoutlined/<nome>/<variante>/24px.xml`:

| Aba | Nome | Contorno (`default`) | Preenchido (`fill1`) |
| --- | --- | --- | --- |
| Notas | `edit_square` | `ic_aba_notas.xml` | `ic_aba_notas_cheio.xml` |
| Fixadas | `keep` | `ic_aba_fixadas.xml` | `ic_aba_fixadas_cheio.xml` |
| Calendário | `calendar_today` | `ic_aba_calendario.xml` | `ic_aba_calendario_cheio.xml` |
| Perfil | `person` | `ic_aba_perfil.xml` | `ic_aba_perfil_cheio.xml` |

- `app/src/main/java/io/github/ton06/caderno/ui/TelaPrincipal.kt`: alterar só o enum `Aba`, o `icon` do `NavigationBarItem` e os imports.
- `app/src/test/java/io/github/ton06/caderno/ui/BarraInferiorTest.kt`: criar.
- `app/src/test/java/io/github/ton06/caderno/ui/ContrasteTest.kt`: alterar os nomes dos dois pares.

`CartaoNota.kt` não muda: a constante `ALFINETE` continua em uso no cartão.

## Contratos

Nenhum: a spec não conversa com outro repositório.

## Riscos

- **Captura de imagem no Robolectric**: o projeto já usa `GraphicsMode.NATIVE`, mas ainda não captura telas, e isso não foi ensaiado aqui. Conferir em T01. Se `captureToImage` não funcionar, desenhar a `View` em um `Bitmap` no próprio teste; não adicionar biblioteca.
- **XML baixado**: ele traz `android:tint="?attr/colorControlNormal"`, atributo que o tema do app pode não ter. Remover essa linha; o `Icon` aplica a cor.
- **Aviso `VectorPath` do lint**: o contorno de `person` tem 926 caracteres e pode gerar aviso. Avisos não derrubam o build deste projeto.
- **Conflito com a spec 03**: as duas tocam `TelaPrincipal.kt`, em trechos diferentes. Manter o diff restrito ao enum, ao ícone e aos imports.
