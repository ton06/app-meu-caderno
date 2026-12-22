#!/usr/bin/env bash
# Roda o Gradle do projeto dentro do container de build.
#
# Uso: scripts/gradle.sh <tarefas e opções do Gradle>
#   scripts/gradle.sh testDebugUnitTest lintDebug assembleDebug
#
# Constrói a imagem a partir do Containerfile quando ela não existe localmente.
# A tag é derivada do conteúdo do Containerfile, então mudar o arquivo gera uma
# imagem nova. Usa podman; no CI, CONTAINER=docker.
set -euo pipefail

raiz=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
motor=${CONTAINER:-podman}
repositorio=${IMAGEM_REPOSITORIO:-ghcr.io/ton06/app-meu-caderno-build}
tag=$(sha256sum "$raiz/Containerfile" | cut -c1-12)
imagem=${IMAGEM:-$repositorio:$tag}

if [ "${1:-}" = "--imagem" ]; then
  echo "$imagem"
  exit 0
fi

if ! "$motor" image inspect "$imagem" >/dev/null 2>&1; then
  echo "==> construindo a imagem de build $imagem" >&2
  "$motor" build -t "$imagem" -f "$raiz/Containerfile" "$raiz" >&2
fi

opcoes=(--rm -w /workspace)
if [ "$motor" = "podman" ]; then
  # :z aplica o rótulo SELinux compartilhado (Fedora/Bazzite em modo Enforcing).
  opcoes+=(-v "$raiz:/workspace:z" --userns=keep-id -v app-meu-caderno-gradle:/gradle:U)
else
  # Criar antes: se o Docker criar a pasta do volume, ela fica com dono root.
  cache=${GRADLE_CACHE:-$HOME/.gradle-container}
  mkdir -p "$cache"
  # O uid do runner não existe na imagem, então não há HOME; o AGP precisa de
  # um ~/.android gravável.
  opcoes+=(-v "$raiz:/workspace" -u "$(id -u):$(id -g)" -v "$cache:/gradle"
           -e HOME=/tmp -e ANDROID_USER_HOME=/gradle/android)
fi
# Teste com Memos real (spec 05): repassa o endereço e usa a rede do host.
if [ -n "${MEMOS_URL:-}" ]; then opcoes+=(-e MEMOS_URL --network host); fi
# Assinatura da publicação (spec 09): repassa só o nome, o valor fica no ambiente.
for variavel in CADERNO_ASSINATURA_ARQUIVO CADERNO_ASSINATURA_SENHA CADERNO_ASSINATURA_ALIAS; do
  if [ -n "${!variavel:-}" ]; then opcoes+=(-e "$variavel"); fi
done
[ -t 0 ] && [ -t 1 ] && opcoes+=(-it)

exec "$motor" run "${opcoes[@]}" "$imagem" ./gradlew --no-daemon "$@"
