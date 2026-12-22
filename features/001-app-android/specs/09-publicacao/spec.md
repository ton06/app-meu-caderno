# Spec 09: publicação

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H7 (instalar e atualizar pelo APK das Releases)
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

Cada tag `vX.Y.Z` na `main` vira uma Release do GitHub com um APK assinado sempre com a mesma chave, que instala por cima da versão anterior.

## Requisitos

- **R1**: `scripts/versao.sh` converte `vX.Y.Z` em `X.Y.Z` e `X*10000 + Y*100 + Z`; recusa qualquer outro formato, Y ou Z acima de 99 e `v0.0.0`.
- **R2**: o build de release só é assinado quando o ambiente traz `CADERNO_ASSINATURA_ARQUIVO`, `CADERNO_ASSINATURA_SENHA` e `CADERNO_ASSINATURA_ALIAS`; sem eles, o build local continua funcionando, sem assinatura.
- **R3**: o workflow `publicar` roda os testes, gera o APK assinado e publica a Release com `caderno-X.Y.Z.apk` e o SHA-256; a tag precisa estar na `main`; a chave é apagada do runner mesmo em falha.
- **R4**: sem os segredos, o workflow falha com "Assinatura não configurada; rode scripts/assistente-assinatura.sh.".
- **R5**: `scripts/assistente-assinatura.sh` gera a chave fora do repositório ou usa uma existente, grava os três segredos sem mostrar a senha, mostra a impressão digital do certificado e pede a confirmação da cópia de segurança.
- **R6**: o README explica como instalar, atualizar e publicar.

## Cenários de aceite

- **A1**: `scripts/test-versao.sh` passa no CI, cobrindo tags válidas e inválidas.
- **A2**: com uma chave de teste no ambiente, `scripts/gradle.sh assembleRelease` gera `app-release.apk`, e o `apksigner verify` aceita.
- **A3**: dada uma tag empurrada sem os segredos, o job falha na etapa da chave com a mensagem de R4.

## Fora do escopo

- Google Play e F-Droid.
- Aviso de atualização dentro do app.
