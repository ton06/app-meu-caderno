# Plano da spec 02: rascunho do editor

- Spec: [spec.md](spec.md)
- Data: 2026-12-24

## Resumo

Uma tabela nova no banco das notas guarda um rascunho por espaço. O `NotasViewModel` mantém essa linha igual ao estado do editor: há texto não guardado, a linha existe; não há, ela some. A gravação ocorre 500 ms depois da última mudança e, sem essa espera, no `onStop`. Guardar grava a nota e apaga o rascunho na mesma transação.

## Contexto técnico

- Linguagem: Kotlin 2.5, `minSdk` 26.
- Bibliotecas: Jetpack Compose, Lifecycle ViewModel, corrotinas, Room 2.8.5.
- Armazenamento: Room, `caderno.db`, hoje na versão 1, com esquema exportado em `app/schemas/`.
- Testes: JUnit e Robolectric, em `app/src/test`.

## Checagem da constituição

| Princípio | Situação |
| --- | --- |
| 1. Nenhuma nota se perde | atende: é o objetivo; nota alterada vira cópia e nota excluída vira nota nova |
| 2. Paridade com o Caderno web | atende: acrescenta proteção e não retira nada |
| 3. Teste antes do código | atende: cada comportamento começa pelo teste |
| 4. Dependência nova só com justificativa | atende: nenhuma |
| 5. Segredos no armazenamento seguro | atende: rascunho é conteúdo, como as notas; o banco já fica fora do backup; o texto não vai para log nem aviso |

## Decisões

Todas são da arquitetura, sem resposta do usuário (**assumidas**).

- **D1, onde fica**: tabela `rascunhos` no `caderno.db`, com `espaco` como chave primária, `notaId` e `base` opcionais e `texto`. `base` é o conteúdo da nota no início da edição.
  - Descartado: `SharedPreferences` ou arquivo. Evitariam a migração, mas não gravam junto com a nota: uma queda entre os dois passos duplicaria ou perderia o texto (R5).
  - Descartado: estado salvo da Activity (`SavedStateHandle`, `rememberSaveable`). Não é acionado quando a pessoa fecha a tela e não serve para textos grandes ([ciclo de vida da Activity](https://developer.android.com/guide/components/activities/activity-lifecycle)).
  - Descartado: marca de rascunho em `notas`. Toda consulta e a sincronização teriam de lembrar de excluí-la (R4).
- **D2, acesso**: as consultas do rascunho ficam no `NotaDao`, e o `RepositorioDeNotas` continua sendo a única porta. A transação de guardar toca as duas tabelas, e os construtores não mudam. Descartado: DAO e repositório próprios, que exigiriam mudar `CadernoApp.kt`, arquivo que a spec 03 também altera.
- **D3, migração**: `AutoMigration(1, 2)`, porque só há uma tabela nova e o esquema 1 está versionado ([migrações do Room](https://developer.android.com/training/data-storage/room/migrating-db-versions)). Nunca usar `fallbackToDestructiveMigration`, que apagaria as notas.
- **D4, quando gravar**: 500 ms depois da última mudança e no `onStop`. A exclusão do rascunho não espera os 500 ms. Descartado: `onPause`, que a documentação desaconselha para gravar dados; em tela dividida, a gravação durante a escrita já cobre. Descartado: gravar a cada tecla, que multiplica as escritas em disco por um ganho de meio segundo.
- **D5, o que garante a sobrevivência**: o `onStop` espera a gravação terminar, por no máximo 2 s. Enquanto ele não retorna, o app ainda não está parado para o sistema, e depois da transação o texto não depende mais do processo. É uma linha de até 20 mil caracteres digitados, então a espera normal é curta. Descartado: só disparar a gravação, porque o app poderia ser encerrado antes do fim.
- **D6, sem travamento**: a gravação roda inteira em `Dispatchers.IO`, sob um `Mutex`, e nenhum trecho dentro dele volta à thread principal; se voltasse, o `onStop` esperaria por si mesmo. Dentro do `Mutex`, ela lê o estado **atual** do editor, e não uma cópia antiga.
- **D7, guardar**: `guardando` passa a ser campo do `EstadoEditor`, no lugar da variável `salvando`, e só impede o toque duplo. A transação roda no mesmo `Mutex`, que marca ali dentro, e não na thread principal, que aquela edição já foi guardada. A gravação do rascunho só é pulada com essa marca. Assim, se o `onStop` chegar antes da transação, ou se ela falhar, o rascunho é gravado; se chegar depois, não é recriado. Ao terminar, o editor só fecha se ainda for o mesmo que pediu para guardar. Descartado: pular a gravação sempre que `guardando` estiver ligado, porque um encerramento antes da transação perderia o texto.
- **D8, conflito**: `editar` recebe a `base` e, na transação, compara com o conteúdo atual da nota. Diferente da `base` e do texto novo: grava também a cópia. Nota ausente ou excluída: cria uma nova. A mesma regra vale para o editor aberto e para o rascunho restaurado, por isso não há verificação separada ao restaurar além da nota que sumiu. A transação confere `atualizadaEm`, como `gravarSeIgual`, e o repositório repete se a linha mudou no meio.
- **D9, restaurar**: o editor recebe `editando = nota atual com conteudo = base`. Assim, `naoGuardado` e a comparação de D8 funcionam sem campo novo.
- **D10, espaço no estado**: `EstadoEditor` ganha `espaco`, e tudo grava nele, não em `espacoAtivo.value`. Ao trocar, a ordem é: preservar o antigo, esvaziar o editor com `restaurando = true`, ler o novo. Com `restaurando` ligado, nada é gravado nem apagado, e `abrirEditor` espera a leitura terminar (R12).
- **D11, tag da cópia**: `TAG_DE_CONFLITO` e a montagem do texto da cópia saem de `sinc/Sincronizador.kt` para `dominio/`, porque `dados/` também passa a usá-las. Descartado: `dados/` importar de `sinc/`, que já depende de `dados/`.
- **D12, aba**: a restauração não muda a aba em que a pessoa está. O editor aparece em Notas, a aba de toda abertura nova. Descartado: forçar a troca, que exigiria mexer em `TelaPrincipal.kt`, tocado pelas specs 01 e 03.

### Interfaces

```kotlin
// dados/
@Entity(tableName = "rascunhos")
data class RascunhoEntidade(@PrimaryKey val espaco: String, val notaId: String?, val base: String?, val texto: String)

data class Rascunho(val texto: String, val editando: Nota?, val originalExcluida: Boolean = false)
enum class Edicao { ATUALIZADA, COM_COPIA, NOTA_NOVA }

// RepositorioDeNotas
suspend fun rascunho(espaco: String): Rascunho?
suspend fun preservar(espaco: String, rascunho: Rascunho?)   // nulo apaga; não chama aoMudar
suspend fun criar(espaco: String, conteudo: String): Nota?   // passa a apagar o rascunho na transação
suspend fun editar(espaco: String, id: String, conteudo: String, base: String? = null): Edicao? // idem; nulo: texto vazio

// NotasViewModel
suspend fun preservarAgora()   // chamado pelo onStop e pela troca de espaço
```

Sem `base`, `editar` não compara versões; só os testes de sincronização a chamam assim. O editor sempre passa a `base`.

## Arquivos

Caminhos a partir de `app/src/main/java/io/github/ton06/caderno/`.

- `dados/Rascunho.kt`: criar, entidade e modelo.
- `dados/BancoCaderno.kt`: alterar, versão 2 e migração.
- `dados/NotaDao.kt`: alterar, consultas do rascunho e transação de guardar.
- `dados/RepositorioDeNotas.kt`: alterar, `rascunho`, `preservar`, `criar` e `editar`.
- `dominio/Conflito.kt`: criar, tag e texto da cópia, movidos de `sinc/`.
- `sinc/Sincronizador.kt`, `sinc/Sincronizacao.kt`: alterar, usar `dominio/Conflito.kt`, sem mudar comportamento.
- `ui/NotasViewModel.kt`: alterar, restauração, gravação, troca de espaço e avisos.
- `MainActivity.kt`: alterar, só acrescentar `onStop`.
- `app/schemas/io.github.ton06.caderno.dados.BancoCaderno/2.json`: gerado pelo build; versionar.

Testes, em `app/src/test/java/io/github/ton06/caderno/`:

- `dados/MigracaoTest.kt`, `ui/RascunhoTest.kt`, `MainActivityTest.kt`: criar.
- `dados/RepositorioDeNotasTest.kt`, `sinc/SincronizadorTest.kt`: alterar, casos novos.
- `sinc/AleatorioTest.kt`, `sinc/MemosRealTest.kt`: alterar, só o import da tag.
- `ui/TelaNotasTest.kt`, `ui/BarraDeFormatacaoTest.kt`, `ui/TelaCalendarioTest.kt`, `ui/TelaPerfilTest.kt`, `ui/BotaoDaContaTest.kt`: esperar a restauração inicial onde o teste usa o editor.

`CadernoApp.kt`, que o índice da funcionalidade previa tocar, não muda.

## Contratos

Nenhum: não há ligação com outro repositório.

## Encontro com a spec 03

- As duas alteram `MainActivity.kt`. Esta só acrescenta `onStop`; se a 03 também o usar, as duas ações convivem, com a gravação do rascunho primeiro.
- A restauração ocorre no `NotasViewModel`, sem depender da tela. A 03 não pode compor o editor, nem mostrar os avisos, antes do desbloqueio.

## Riscos

- **Migração**: é a primeira do app, e um erro impediria a abertura. T01 cria um banco na versão 1 com o SQL do esquema versionado e o abre na 2.
- **Voltar a uma versão anterior do app**: ela não abre o banco na versão 2. As notas não são apagadas, e a versão nova volta a abri-las.
- **Espera no `onStop`**: um banco lento seguraria a saída por até 2 s. Conferir num aparelho com um texto de 20 mil caracteres.
- **Interrupção em plena digitação**: até cerca de meio segundo de texto pode se perder; R3 aceita até 1 segundo. Falta de energia pode perder também a última gravação que o sistema ainda não levou ao disco, como já ocorre com as notas.
- **Digitar enquanto a nota é gravada**: como hoje, letras digitadas entre o toque em Guardar e o editor fechar não entram na nota.
- **`MainActivity` nunca foi aberta em teste**: se o Robolectric não conseguir abri-la, T18 vira conferência manual, registrada em `tarefas.md`; `preservarAgora` continua coberto em T08.
