# Plano da spec 03: bloqueio do app

- Spec: [spec.md](spec.md)
- Data: 2026-12-24

## Resumo

Um `BloqueioViewModel` decide quando o app está bloqueado e o que cada confirmação autoriza. A `MainActivity` informa entrada e saída, abre a confirmação do próprio Android e protege a janela com `FLAG_SECURE`. Bloqueado, o Compose monta só a tela bloqueada; o diário não existe na tela. A sincronização não conhece o bloqueio. Nenhuma dependência nova.

## Contexto técnico

- Linguagem: Kotlin 2.5, `minSdk` 26, `targetSdk` 37.
- Bibliotecas: Jetpack Compose (BOM 2026.12), Material 3, Lifecycle ViewModel, Activity 1.13.1, corrotinas.
- Armazenamento: `SharedPreferences` próprio, `bloqueio`, já fora do backup do Android.
- Testes: JUnit e Robolectric (SDK 35), em `app/src/test`.
- Fatos técnicos: [pesquisa](../../../../docs/pesquisas/2026-12-24-autenticacao-do-aparelho.md).

## Checagem da constituição

| Princípio | Situação |
| --- | --- |
| 1. Nenhuma nota se perde | atende: bloquear só desmonta a tela, o editor vive no `NotasViewModel`; sem bloqueio de tela, o app abre |
| 2. Paridade com o Caderno web | atende: acrescenta proteção e não retira nada; a funcionalidade registra que a web não muda |
| 3. Teste antes do código | atende: as regras nascem de testes do ViewModel |
| 4. Dependência nova só com justificativa | atende: nenhuma |
| 5. Segredos no armazenamento seguro | atende: guarda dois valores sim/não; credenciais e biometria nunca chegam ao app |

## Decisões

Todas são da arquitetura, sem resposta do usuário (**assumidas**).

- **D1, confirmação**: `KeyguardManager.createConfirmDeviceCredentialIntent`, com `@Suppress("DEPRECATION")` e um comentário `atalho:` que manda rever se o método sair do SDK ou falhar em um aparelho. Um só caminho cobre digital e bloqueio de tela do Android 8 ao 17.
  - Descartado: `androidx.biometric` 1.4.0. É a substituta natural, mas traz `fragment`, `appcompat` e `lifecycle-process`, usa a mesma API em parte dos casos e também não restringe à digital. Não resolve nada que falte aqui (princípio 4).
  - Descartado: `BiometricPrompt` da plataforma. Começa na API 28 e muda na 29 e na 30; exigiria mais de um caminho.
  - Custo aceito: a API está obsoleta desde a 29. A troca fica restrita à `MainActivity`.
- **D2, onde vive o estado**: `BloqueioViewModel` no escopo da Activity, como os outros. Ele sobrevive ao giro e nasce de novo quando a tela é encerrada ou o processo morre: exatamente a "abertura nova" da spec.
  - Descartado: estado no `CadernoApp`. O processo pode seguir vivo, por causa da sincronização, depois que a pessoa fecha o app; a abertura seguinte não bloquearia.
  - Descartado: `SavedStateHandle`. Restauraria "desbloqueado" depois da morte do processo, contra P2.
- **D3, os 30 segundos**: `SystemClock.elapsedRealtime()`, injetado como função. O horário é anotado no `onStop` e comparado no `onStart` (`>= 30_000`). Fica só na memória.
  - Descartado: `System.currentTimeMillis()`, que a pessoa pode mudar; `uptimeMillis()`, que para com o aparelho dormindo; um temporizador em segundo plano, que o sistema pode adiar.
  - Descartado: `onPause`, que dispara com o app ainda visível.
- **D4, esconder**: bloqueado, `TelaPrincipal` sai da composição. Somem juntos diálogos, menus, atalhos, foco e leitura por acessibilidade.
  - Descartado: cobrir com uma tela por cima. Diálogos são janelas próprias e ficariam na frente, e o leitor de tela alcançaria as notas.
  - Para R13, o conteúdo fica em um `rememberSaveableStateHolder`, que devolve tela, aba e rolagem. O `EstadoDoCalendario` é lembrado fora do bloqueio e passado pelo parâmetro que já existe.
  - Para R14, o mesmo recurso conserva a chave dos seletores de arquivo: a escolha feita antes do bloqueio é entregue quando a tela volta.
- **D5, pedidos**: o ViewModel guarda o pedido em curso (`DESBLOQUEAR`, `LIGAR`, `DESLIGAR`), e cada resposta o consome. Resposta sem pedido é ignorada, então nenhuma confirmação serve duas vezes. Pedido novo substitui o anterior; não há trava que possa deixar o botão morto.
- **D6, ordem da volta**: em parte das versões a confirmação cobre o app, que passa por `onStop` e `onStart`. O resultado é registrado pela Activity (`registerForActivityResult` em campo), que só o entrega depois do `onStart`. Uma confirmação bem-sucedida que demorou mais de 30 segundos é tratada por último e deixa o app aberto.
- **D7, sem bloqueio de tela**: `isDeviceSecure()` é conferido ao criar o ViewModel, a cada `onStart`, a cada pedido e de novo antes de gravar "ligado". A tela do Android responde sucesso quando não há método configurado, e só essa conferência impede ligar sem proteção.
- **D8, abrir sozinha**: `ComBloqueio` pergunta ao ViewModel, em um `LaunchedEffect`, se ainda pode oferecer. A permissão nasce na passagem para bloqueado e é gasta uma vez. Descartado: abrir no `onStart` ou `onResume`, que entraria em laço depois de cada cancelamento.
- **D9, privacidade visual**: `FLAG_SECURE` na janela, aplicado no `onCreate` antes do `setContent` e a cada mudança do estado. Diálogos e menus do Compose herdam a proteção. Descartado: `setRecentsScreenshotEnabled`, que não existe no Android 8 e não cobre capturas.
- **D10, avisos da sincronização**: `Sincronizacao.mensagens` passa de `MutableSharedFlow` para `Channel(8, DROP_OLDEST)`, com `receiveAsFlow()`, como os ViewModels já fazem. Hoje, sem ninguém ouvindo, o aviso se perde. Efeito para quem não usa o bloqueio: um aviso de sincronização feita antes de a tela existir aparece na abertura. Descartado: `replay`, que repetiria avisos já vistos a cada desbloqueio.
- **D11, tamanho**: cabe em um PR. A estimativa é de cerca de 300 linhas de código, mais testes. H5 ocupa poucas linhas e fica; não há corte nem spec 04.

### Interfaces

```kotlin
// dados/PreferenciaDeBloqueio.kt
class PreferenciaDeBloqueio(prefs: SharedPreferences) {
    var ligado: Boolean               // padrão: false
    var desativacaoPorAvisar: Boolean // padrão: false
}

// ui/BloqueioViewModel.kt
enum class Pedido { DESBLOQUEAR, LIGAR, DESLIGAR }
enum class AvisoDoBloqueio { SEM_BLOQUEIO_DE_TELA, DESATIVADO }
data class EstadoDoBloqueio(val ligado: Boolean, val bloqueado: Boolean, val aviso: AvisoDoBloqueio? = null)

class BloqueioViewModel(
    prefs: PreferenciaDeBloqueio,
    temBloqueioDeTela: () -> Boolean,
    relogio: () -> Long = SystemClock::elapsedRealtime,
) : ViewModel() {
    val estado: StateFlow<EstadoDoBloqueio>
    fun aoEntrar()                     // onStart
    fun aoSair()                       // onStop
    fun pedir(pedido: Pedido): Boolean // true: a Activity abre a confirmação
    fun responder(confirmou: Boolean)
    fun podeOferecer(): Boolean        // true uma vez por bloqueio
    fun fecharAviso()
}

// ui/TelaBloqueada.kt
@Composable
fun ComBloqueio(vm: BloqueioViewModel, aoPedir: (Pedido) -> Unit, conteudo: @Composable () -> Unit)

// TelaPrincipal e TelaPerfil: parâmetros novos, opcionais
bloqueio: Boolean? = null,             // nulo: a opção não aparece (testes existentes)
aoMudarBloqueio: () -> Unit = {},
```

Se a confirmação não puder ser aberta (`ActivityNotFoundException` ou intent nulo), a Activity chama `responder(false)`: nada muda.

## Arquivos

Caminhos a partir de `app/src/main/java/io/github/ton06/caderno/`.

- `dados/PreferenciaDeBloqueio.kt`: criar.
- `ui/BloqueioViewModel.kt`: criar, regras.
- `ui/TelaBloqueada.kt`: criar, `ComBloqueio`, tela bloqueada e os dois avisos.
- `MainActivity.kt`: alterar, ViewModel, confirmação, `onStart`, `onStop`, `FLAG_SECURE` e `ComBloqueio` em volta de `TelaPrincipal`. A tela bloqueada usa o tema sem os planos de fundo (P6).
- `CadernoApp.kt`: alterar, a preferência.
- `ui/TelaPrincipal.kt`: alterar, só repassar os dois parâmetros a `TelaPerfil`.
- `ui/TelaPerfil.kt`: alterar, a opção com `Switch`, no estilo de "Papel de carta" em `TelaAparencia.kt`.
- `sinc/Sincronizacao.kt`: alterar, D10.

Não mudam: `AndroidManifest.xml`, `app/build.gradle.kts` e `gradle/libs.versions.toml`.

Testes, em `app/src/test/java/io/github/ton06/caderno/`:

- `ui/BloqueioViewModelTest.kt`, `ui/TelaBloqueadaTest.kt`, `BloqueioNaActivityTest.kt`, `sinc/AvisosDaSincronizacaoTest.kt`: criar.
- `ui/TelaPerfilTest.kt`: alterar, casos da opção.

## O que se testa sem aparelho

| Sem aparelho (JUnit e Robolectric) | Só uma pessoa, em aparelho real |
| --- | --- |
| Prazo, aberturas, pedidos, respostas e avisos, com relógio e bloqueio de tela falsos | Digital, desenho, PIN e senha de verdade; rosto, se houver |
| Conteúdo, diálogos e atalhos fora da tela bloqueada | Telas de confirmação alteradas por fabricantes |
| Volta à mesma aba e ao mesmo texto | Clarão do conteúdo antes da tela bloqueada |
| `FLAG_SECURE` ligado e desligado na janela | Recentes, captura e gravação realmente sem conteúdo |
| Avisos da sincronização esperando | Atualização por cima da versão publicada |

## Contratos

Nenhum: não há ligação com outro repositório.

## Encontro com as outras specs

- **02, `MainActivity.kt`**: as duas usam o `onStop`. `aoSair()` vem **antes** de `preservarAgora()`: só anota o horário, na memória, e a gravação do rascunho pode levar até 2 segundos, que adiariam o prazo. O plano da 02 sugere a ordem contrária; a troca não afeta a gravação.
- **02, `sinc/Sincronizacao.kt`**: a 02 muda o uso da tag de conflito; esta, o canal de avisos. Trechos vizinhos, conflito pequeno.
- **02, testes**: ela cria `MainActivityTest.kt`; esta usa outro arquivo para não colidir.
- **01, `ui/TelaPrincipal.kt`**: trechos diferentes; conflito provável só nos imports.

## Riscos

- **Clarão do conteúdo ao voltar**: o estado muda no `onStart`, antes do desenho, mas isso vem da leitura do Compose. Conferir no aparelho (T15). Se ocorrer, esconder a view raiz no `onStart` até a tela bloqueada ser montada.
- **Fabricantes**: a tela de confirmação pode variar. Conferir em pelo menos um aparelho que altere o Android puro.
- **`FLAG_SECURE` não é absoluto**: o Google declara falhas em alguns aparelhos com Android 11 ou anterior, e C8 pede 100%. O app usa o recurso público disponível desde o Android 8; o limite está em P13.
- **QA pela tela**: com o bloqueio ligado, as capturas da automação devem sair vazias. A conferência usa a árvore de acessibilidade ou uma foto do aparelho.
- **`MainActivity` em teste**: nenhum teste a abre hoje. Se o Robolectric não conseguir, os casos de T09 viram conferência manual, registrada em `tarefas.md`; as regras seguem cobertas em T02 a T05.
- **API obsoleta**: rever D1 a cada aumento do `targetSdk`.
