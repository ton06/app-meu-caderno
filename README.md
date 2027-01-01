# Meu diário de pensamentos

App Android nativo para escrever um diário. É a versão para celular do Caderno, cliente de notas para o [Memos](https://github.com/usememos/memos). Funciona sem conexão e sincroniza quando a rede volta.

O desenvolvimento segue o fluxo orientado a especificação do pacote [apm-base](https://github.com/ton06/apm-base):

- [constituição](docs/constituicao.md)
- [funcionalidade 001](features/001-app-android/funcionalidade.md) e as specs dela
- [funcionalidade 002](features/002-diario-de-pensamentos/funcionalidade.md) e as specs dela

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

Ele grava tudo como segredo do repositório. Nenhum endereço ou identificador da tailnet fica no git nem nos logs do Actions, que são públicos. Sem essa configuração, o job é pulado com um aviso.

## Instalar e atualizar

1. Baixe o `caderno-X.Y.Z.apk` da versão mais recente nas [Releases](https://github.com/ton06/app-meu-caderno/releases).
2. Confira, se quiser, o arquivo contra o `.sha256` publicado ao lado:

   ```bash
   sha256sum -c caderno-X.Y.Z.apk.sha256
   ```

3. Abra o APK no telefone e permita a instalação de apps dessa origem quando o Android pedir.

Para atualizar, instale o APK novo por cima do anterior; as notas e os servidores continuam. Toda versão é assinada com a mesma chave, e é isso que permite instalar por cima.

## Publicar uma versão

Uma vez, configure a chave de assinatura:

```bash
scripts/assistente-assinatura.sh
```

O assistente gera a chave fora do repositório, ou usa uma que você já tem, e grava os segredos `CADERNO_KEYSTORE_BASE64`, `CADERNO_KEYSTORE_SENHA` e `CADERNO_KEYSTORE_ALIAS`. Guarde a cópia de segurança que ele pede: sem a mesma chave, o Android recusa as atualizações.

Depois, para cada versão, crie uma tag `vX.Y.Z` num commit da `main`:

```bash
git switch main && git pull
git tag v0.1.0 && git push origin v0.1.0
```

O workflow `.github/workflows/publicar.yml`:

1. roda os testes;
2. gera o APK assinado, com `versionName` = `X.Y.Z` e `versionCode` = `X*10000 + Y*100 + Z` (veja `scripts/versao.sh`);
3. confere a assinatura;
4. cria a Release **em rascunho**, com o APK assinado e o SHA-256.

A Release nasce em rascunho, visível só para quem tem acesso ao repositório. Baixe o APK do rascunho, instale no telefone e teste antes de mostrar para todo mundo. Para publicar:

- na web: abra a Release nas [Releases](https://github.com/ton06/app-meu-caderno/releases) e use "Publish release"; ou
- no terminal: `gh release edit vX.Y.Z --draft=false`.

Se o teste no telefone falhar, corrija o problema num commit da `main` e publique uma nova tag de patch (`vX.Y.1`, `vX.Y.2`, …). O que fazer com a tag antiga e o rascunho dela é escolha sua: apagar os dois ou deixar.

Sem os segredos, a publicação falha e pede o assistente.

## Agentes e skills

As skills e os agentes vêm do `apm-base` e não são versionados aqui. Para instalá-los:

```bash
apm install && apm compile && apm install
```
