# Plano da spec 09: publicação

- Spec: [spec.md](spec.md)

## Resumo

Um script puro para a versão (com teste em bash), a assinatura lida do ambiente no `build.gradle.kts`, o `gradle.sh` repassando só os nomes dessas variáveis para o container, um workflow novo para as tags e um assistente para o dono.

## Checagem da constituição

- Princípio 3: `test-versao.sh` antes do script; A2 conferido localmente com uma chave descartável.
- Princípio 5: chave e senha só nos segredos e no ambiente do passo; `-e NOME` no container, sem o valor na linha de comando; `.assinatura/`, `*.p12` e `*.jks` no `.gitignore`.
- Amendment 1.1.0: o workflow roda em `ubuntu-latest`, sem a tailnet.

## Decisões

- PKCS12 com uma senha só: o `keytool` não aceita senhas diferentes para a loja e para a chave nesse formato.
- A chave vai para `.assinatura/` na raiz do projeto, que está montada no container e fora do git; o Gradle resolve o caminho relativo à raiz.
- O APK de release sai com `minify` e `shrinkResources`, e o `lintVitalRelease` roda junto. A2 confere que o R8 não quebra o build.
- O `apksigner verify` roda na imagem de build, que já tem o build-tools.
- Release com `--generate-notes`: o texto é a lista dos PRs desde a tag anterior.

## Arquivos

- `scripts/versao.sh`, `scripts/test-versao.sh`, `scripts/assistente-assinatura.sh`
- `app/build.gradle.kts`, `scripts/gradle.sh`, `.github/workflows/publicar.yml`, `.github/workflows/ci.yml` (roda o teste novo), `.gitignore`, `README.md`
