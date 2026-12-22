# Plano da spec 01: base do projeto

- Spec: [spec.md](spec.md)
- Data: 2026-12-21

## Resumo

Projeto Android de um módulo (`app`) com Gradle Kotlin DSL e catálogo de versões; um `Containerfile` com JDK 21 e Android SDK; o script `scripts/gradle.sh`, que roda o Gradle dentro do container; um workflow de CI com três jobs (imagem, build, fumaça); e o assistente `scripts/assistente-tailscale.sh`.

## Contexto técnico

Versões conferidas nos repositórios oficiais em 2026-12-21:

- Gradle 9.9.4 (wrapper), Android Gradle Plugin 9.5.3, Kotlin 2.5.0 (com o plugin do compilador do Compose de mesma versão), Compose BOM 2026.12.00.
- Android: `compileSdk` 37.2 (o Compose BOM 2026.12 exige a API 37.1 ou mais nova), `targetSdk` 37, `minSdk` 26; build-tools 37.0.0; command-line tools 17093898.
- JDK 21 (Eclipse Temurin, Ubuntu).
- Testes de unidade com JUnit 4 (`testDebugUnitTest`); lint do Android (`lintDebug`).
- Memos 26.11.3: a API v1 foi removida; a versão do servidor está em `GET /api/instance/profile`, que é pública (conferido com o container oficial).

## Checagem da constituição

| Princípio | Situação |
| --- | --- |
| 1. Nenhuma nota se perde | não se aplica (sem dados nesta spec) |
| 2. Paridade com o Caderno web | não se aplica |
| 3. Teste antes do código | atende: o teste de unidade do nome do app e os testes do script de fumaça vêm antes |
| 4. Dependência nova só com justificativa | atende: só o mínimo para um app Compose (core-ktx, activity-compose, material3, BOM); justificativas abaixo |
| 5. Segredos só no armazenamento seguro | atende: nada de segredo no app; no CI, CA e endereço vêm de segredos e variáveis do repositório |

## Decisões

- **Wrapper do Gradle versionado** (`gradlew` e `gradle/wrapper/`), com `distributionSha256Sum`. Alternativa descartada: Gradle instalado na imagem, porque obriga a reconstruir a imagem a cada versão do Gradle.
- **SDK pré-instalado na imagem** (platform 37.2, build-tools 37.0.0, platform-tools) e licenças aceitas. Se o AGP pedir outro componente, ele baixa sozinho.
- **Cache do Gradle fora do container**, em um volume nomeado (`app-meu-caderno-gradle`), para builds locais rápidos.
- **Tag da imagem = os 12 primeiros caracteres do SHA-256 do `Containerfile`**. Alternativa descartada: `latest`, porque não é reprodutível.
- **Job de imagem:** tenta baixar a tag do GHCR. Se não existir, constrói e, só em push para a `main`, publica. O job de build usa a imagem do GHCR ou a construída localmente.
- **Fumaça:** `tailscale/github-action@v4` com OIDC. A tag, o endereço do servidor e a CA vêm de variáveis e segredos do repositório (`vars.TS_OAUTH_CLIENT_ID`, `vars.TS_AUDIENCE`, `vars.TS_TAGS`, `vars.CADERNO_URL`, `secrets.CADERNO_CA_PEM`). Sem `TS_OAUTH_CLIENT_ID`, o job emite um aviso e termina. A verificação é feita por `scripts/fumaca.sh`, testável fora do CI.
- **Ícone:** o `icon.svg` da PWA convertido em vector drawable para o foreground do ícone adaptativo, com o fundo em cor sólida.
- **Dependências:** `androidx.core:core-ktx` (APIs do Android em Kotlin), `androidx.activity:activity-compose` (`setContent`), `androidx.compose.material3` (tema e componentes) e `junit` (testes). Nenhuma outra.

## Arquivos

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`: criar.
- `gradlew`, `gradlew.bat`, `gradle/wrapper/*`: gerar com o Gradle 9.9.4.
- `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`: criar.
- `app/src/main/java/io/github/ton06/caderno/MainActivity.kt`, `AppInfo.kt`, `ui/TelaInicial.kt`, `ui/Tema.kt`: criar.
- `app/src/main/res/` (ícone adaptativo, `strings.xml`, tema XML mínimo): criar.
- `app/src/test/java/io/github/ton06/caderno/AppInfoTest.kt`: criar.
- `Containerfile`, `scripts/gradle.sh`, `scripts/fumaca.sh`, `scripts/test-fumaca.sh`, `scripts/assistente-tailscale.sh`: criar.
- `.github/workflows/ci.yml`: criar.
- `README.md`: criar, com como compilar.

## Contratos

Nenhum: esta spec não fala com outro repositório. A fumaça só lê endpoints públicos do Memos.

## Riscos

- Combinação recente de AGP 9.5, Kotlin 2.5 e Gradle 9.9: validar com o build real no container antes de seguir.
- Rootless podman com volume do projeto: usar `--userns=keep-id` para que os arquivos gerados sejam do usuário.
- O job de fumaça só pode ser verificado de ponta a ponta depois de o dono rodar o assistente.
