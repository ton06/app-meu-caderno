#!/usr/bin/env bash
# Testes do scripts/versao.sh: tag vX.Y.Z -> versionName e versionCode.
set -euo pipefail

versao="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/versao.sh"
falhas=0

aceita() { # tag, saída esperada
  local obtido
  if obtido=$("$versao" "$1" 2>/dev/null) && [ "$obtido" = "$2" ]; then
    echo "ok   $1 -> $2"
  else
    echo "FALHOU $1: esperado \"$2\", obtido \"${obtido:-erro}\""; falhas=$((falhas + 1))
  fi
}

recusa() { # tag
  if "$versao" "$1" >/dev/null 2>&1; then
    echo "FALHOU $1: deveria ser recusada"; falhas=$((falhas + 1))
  else
    echo "ok   $1 recusada"
  fi
}

aceita v0.1.0 "0.1.0 100"
aceita v1.2.3 "1.2.3 10203"
aceita v0.0.1 "0.0.1 1"
aceita v2.99.99 "2.99.99 29999"
aceita v10.0.0 "10.0.0 100000"
recusa v0.0.0
recusa 1.2.3
recusa v1.2
recusa v1.2.3-beta
recusa v1.100.0
recusa v1.2.100
recusa v01.2.3
recusa ""

[ "$falhas" -eq 0 ] || { echo "$falhas falha(s)"; exit 1; }
echo "todos os casos passaram"
