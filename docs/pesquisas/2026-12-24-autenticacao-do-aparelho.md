# Pesquisa: como confirmar a identidade com a digital ou o bloqueio de tela, do Android 8 ao 17?

- Data: 2026-12-24
- Versões consideradas: Android 8.0 a 17 (API 26 a 37), `androidx.biometric` 1.4.0, Compose UI 1.13.1, Activity 1.13.1, Robolectric 4.18.1

Conta como resposta: uma API pública que aceite digital **ou** desenho, PIN e senha em todas as versões, com o custo de cada alternativa.

## Resposta

`KeyguardManager.createConfirmDeviceCredentialIntent` abre a tela de confirmação do próprio Android em todas as versões do app, sem biblioteca nova, e aceita a digital e o bloqueio de tela. Está obsoleta desde a API 29, mas continua no Android 17. O app não consegue restringir a biometria à digital: o sistema pode oferecer o rosto. `isDeviceSecure()` diz se há desenho, PIN ou senha. `SystemClock.elapsedRealtime()` mede os 30 segundos sem depender do relógio da pessoa. `FLAG_SECURE` cobre recentes e capturas, com limites em alguns aparelhos.

## Evidências

### Confirmação de identidade

- A API existe desde a 21 e aceita biometria quando cadastrada — [KeyguardManager](https://developer.android.com/reference/android/app/KeyguardManager#createConfirmDeviceCredentialIntent(java.lang.CharSequence,%20java.lang.CharSequence)), trecho: "confirm credentials (pin, pattern, password or biometrics if enrolled)" e "Deprecated in API level 29".
- Ela devolve nulo sem bloqueio de tela, e o método continua público no Android 17 — [KeyguardManager.java, android-17.0.0_r1](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-17.0.0_r1/core/java/android/app/KeyguardManager.java), trecho: "if (!isDeviceSecure()) return null;".
- Android 8.0, 8.1 e 9: a tela de desenho, PIN ou senha também escuta a digital quando o pedido vem de outro app — [ConfirmDeviceCredentialBaseFragment.java, android-9.0.0_r1](https://android.googlesource.com/platform/packages/apps/Settings/+/refs/tags/android-9.0.0_r1/src/com/android/settings/password/ConfirmDeviceCredentialBaseFragment.java), trecho: "if (isFingerprintAllowed()) { mFingerprintHelper.startListening(); }"; o pedido externo liga a opção em [ChooseLockSettingsHelper.java](https://android.googlesource.com/platform/packages/apps/Settings/+/refs/tags/android-9.0.0_r1/src/com/android/settings/password/ChooseLockSettingsHelper.java), trecho: "ALLOW_FP_AUTHENTICATION, external".
- Android 10 em diante: a mesma API abre o diálogo de biometria do sistema e cai para o bloqueio de tela — [ConfirmDeviceCredentialActivity.java, android-10.0.0_r1](https://android.googlesource.com/platform/packages/apps/Settings/+/refs/tags/android-10.0.0_r1/src/com/android/settings/password/ConfirmDeviceCredentialActivity.java), trecho: "All other errors go to some version of CC".
- **Cuidado:** aberta sem nenhum bloqueio de tela, essa tela responde sucesso — mesmo arquivo, trecho: "No pattern, password or PIN set." seguido de "setResult(Activity.RESULT_OK)". Por isso o app precisa conferir `isDeviceSecure()` por conta própria.
- `isDeviceSecure()` existe desde a API 23 e só considera PIN, desenho ou senha — [KeyguardManager](https://developer.android.com/reference/android/app/KeyguardManager#isDeviceSecure()), trecho: "set to PIN, pattern, or password, as opposed to swipe or none".

### Reconhecimento facial

- No Android 17, a tela aberta por essa API aceita por padrão qualquer biometria da classe 2 ou superior — [ConfirmDeviceCredentialActivity.java, android-17.0.0_r1](https://android.googlesource.com/platform/packages/apps/Settings/+/refs/tags/android-17.0.0_r1/src/com/android/settings/password/ConfirmDeviceCredentialActivity.java), trecho: "Authenticators.DEVICE_CREDENTIAL | BiometricManager.Authenticators.BIOMETRIC_WEAK".
- A biblioteca `androidx.biometric` também não separa digital de rosto: escolhe-se a classe, não o tipo — [código da 1.4.0](https://dl.google.com/dl/android/maven2/androidx/biometric/biometric/1.4.0/biometric-1.4.0-sources.jar), `BiometricManager.Authenticators`, trecho: "Any biometric (e.g. fingerprint, iris, or face)", tanto em `BIOMETRIC_STRONG` quanto em `BIOMETRIC_WEAK`.

### Alternativas

- `androidx.biometric` 1.4.0 é estável desde 2026-12-02 e aceita `ComponentActivity` — [notas de versão](https://developer.android.com/jetpack/androidx/releases/biometric), trecho: "use `ComponentActivity` instead `FragmentActivity` for broader compatibility".
- Ela traz `fragment`, `appcompat` e `lifecycle-process` — [POM da 1.4.0](https://dl.google.com/dl/android/maven2/androidx/biometric/biometric/1.4.0/biometric-1.4.0.pom). O AAR tem 480.936 bytes, antes da redução do R8.
- Ela mesma usa `createConfirmDeviceCredentialIntent` em parte dos casos — código da 1.4.0, `internal/ui/ConfirmCredentialUiLauncher.kt`, trecho: "keyguardManager.createConfirmDeviceCredentialIntent(title, credentialDescription)".
- O bloqueio de tela dentro do diálogo de biometria não vale para todas as versões — [guia de biometria](https://developer.android.com/identity/sign-in/biometric-auth), trecho: "aren't supported on Android 10 (API level 29) and lower: `DEVICE_CREDENTIAL` and `BIOMETRIC_STRONG | DEVICE_CREDENTIAL`".

### Relógio

- `elapsedRealtime()` conta o tempo desde a inicialização, inclusive com o aparelho dormindo — [SystemClock](https://developer.android.com/reference/android/os/SystemClock), trecho: "guaranteed to be monotonic, and continues to tick even when the CPU is in power saving modes".
- O relógio de parede não serve — mesma página, trecho: "can be set by the user or the phone network".
- `uptimeMillis()` também não — mesma página, trecho: "This clock stops when the system enters deep sleep".

### Ciclo de vida

- `onStop` é chamado quando a tela deixa de ser visível — [Activity.java, android-16.0.0_r1](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-16.0.0_r1/core/java/android/app/Activity.java), trecho: "Called when the activity is no longer visible to the user".
- Voltar na tela inicial: até o Android 11, encerra a tela; do 12 em diante, só a manda para segundo plano — [mudanças do Android 12](https://developer.android.com/about/versions/12/behavior-changes-all), trecho: "the system now moves the activity and its task to the background instead of finishing the activity".
- Um resultado registrado pela Activity só é entregue a partir do `ON_START` — [código do Activity 1.13.1](https://dl.google.com/dl/android/maven2/androidx/activity/activity/1.13.1/activity-1.13.1-sources.jar), `ActivityResultRegistry.register`: o retorno é ligado no `ON_START` e desligado no `ON_STOP`, e o que chegar antes fica pendente.
- O Compose para de recompor enquanto a tela está parada — [código do Compose UI 1.13.1](https://dl.google.com/dl/android/maven2/androidx/compose/ui/ui-android/1.13.1/ui-android-1.13.1-sources.jar), `WindowRecomposer.android.kt`, trecho: "Lifecycle.Event.ON_STOP -> { ... recomposer.pauseCompositionFrameClock()".

### Recentes e capturas

- `FLAG_SECURE` impede capturas e a exibição em telas não seguras — [WindowManager.LayoutParams](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#FLAG_SECURE), trecho: "preventing it from appearing in screenshots or from being viewed on non-secure displays".
- A imagem tirada quando o app vai para segundo plano sai em branco — [guia de atividades sensíveis](https://developer.android.com/security/fraud-prevention/activities), trecho: "When the screenshot is taken the resulting image is blank".
- Há limites declarados pelo Google — mesma página, trechos: "In some cases it does not correctly predict if screen recording is active" e "For Android 11 (API 30) and lower `FLAG_SECURE` is able to help around 70% of the devices reliably [...] on certain devices keyboard taps can be recorded".
- Diálogos e menus do Compose copiam a proteção da janela que os abriu — código do Compose UI 1.13.1, `AndroidDialog.android.kt` e `AndroidPopup.android.kt`, trecho: "securePolicy: SecureFlagPolicy = SecureFlagPolicy.Inherit".

### Testes

- O Robolectric simula a presença do bloqueio de tela com `setIsDeviceSecure` e devolve a resposta de uma tela aberta com `receiveResult` — [ShadowKeyguardManager.java](https://github.com/robolectric/robolectric/blob/robolectric-4.18.1/shadows/framework/src/main/java/org/robolectric/shadows/ShadowKeyguardManager.java) e [ShadowActivity.java](https://github.com/robolectric/robolectric/blob/robolectric-4.18.1/shadows/framework/src/main/java/org/robolectric/shadows/ShadowActivity.java).

## Não confirmado

- O comportamento em telas alteradas por fabricantes: só o código do Android puro foi lido. Exige aparelho real.
- Se o gesto de abrir os recentes mostra a janela viva por um instante antes da miniatura vazia. Exige aparelho real.
- Inferência: ao voltar depois do prazo, a tela bloqueada é desenhada já no primeiro quadro, porque o estado muda no `onStart`, antes do desenho. Vem da leitura do Compose e não foi executada.
- Nada foi executado em aparelho ou emulador.
