# Caderno para Android

App Android nativo do Caderno, cliente de notas para o [Memos](https://github.com/usememos/memos). Funciona sem conexão e sincroniza quando a rede volta.

O desenvolvimento segue o fluxo orientado a especificação do pacote [apm-base](https://github.com/ton06/apm-base):

- [constituição](docs/constituicao.md)
- [funcionalidade 001](features/001-app-android/funcionalidade.md) e as specs dela

## Compilar

É preciso ter `podman`. O JDK e o Android SDK ficam dentro do container de build.

```bash
scripts/gradle.sh testDebugUnitTest lintDebug assembleDebug
```

Na primeira execução, o script constrói a imagem a partir do `Containerfile`. O APK sai em `app/build/outputs/apk/debug/`.

## CI

O workflow `.github/workflows/ci.yml` roda no `ubuntu-latest`:

- **build**: testes dos scripts, testes de unidade, lint e o APK de depuração. Roda em push para branches de spec e em PR para a `main`.
- **fumaca**: um teste somente leitura contra o servidor do Caderno, pela tailnet. Roda só manualmente ou no push para a `main`.

Para configurar a fumaça, rode uma vez o assistente:

```bash
scripts/assistente-tailscale.sh
```

Ele grava as variáveis e o segredo do repositório. Nenhum endereço ou identificador da tailnet fica no git. Sem essa configuração, o job é pulado com um aviso.

## Agentes e skills

As skills e os agentes vêm do `apm-base` e não são versionados aqui. Para instalá-los:

```bash
apm install && apm compile && apm install
```
