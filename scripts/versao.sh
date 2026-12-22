#!/usr/bin/env bash
# Converte a tag de publicação em versionName e versionCode (spec 09).
#
# Uso: scripts/versao.sh v1.2.3    ->    1.2.3 10203
#
# versionCode = X*10000 + Y*100 + Z: sobe sempre que a tag sobe, como o Android
# exige para instalar por cima. Por isso Y e Z vão de 0 a 99.
set -euo pipefail

tag=${1:-}
if [[ ! "$tag" =~ ^v(0|[1-9][0-9]*)\.(0|[1-9][0-9]?)\.(0|[1-9][0-9]?)$ ]]; then
  echo "erro: a tag \"$tag\" não está no formato vX.Y.Z (Y e Z de 0 a 99)" >&2
  exit 1
fi
maior=${BASH_REMATCH[1]}
menor=${BASH_REMATCH[2]}
correcao=${BASH_REMATCH[3]}
codigo=$((maior * 10000 + menor * 100 + correcao))
if [ "$codigo" -lt 1 ]; then
  echo "erro: v0.0.0 não é uma versão publicável" >&2
  exit 1
fi
echo "$maior.$menor.$correcao $codigo"
