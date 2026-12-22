#!/usr/bin/env bash
# Testes do scripts/fumaca.sh com um curl falso: nada sai para a rede.
set -euo pipefail

raiz=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# curl falso: registra os argumentos e responde conforme a URL e o cenário.
cat > "$tmp/curl" <<'FAKE'
#!/usr/bin/env bash
printf '%s\n' "$*" >> "$FAKE_LOG"
url=${!#}
case "$url" in
  */api/instance/profile) corpo="{\"version\":\"$FAKE_VERSAO\",\"accessMode\":\"INSTANCE_ACCESS_MODE_PRIVATE\"}"; codigo=200 ;;
  */backgrounds/health)
    if [ "${FAKE_FUNDOS_HTML:-}" = 1 ]; then corpo='<!doctype html><html></html>'; else corpo='{"status":"ok"}'; fi
    codigo=$FAKE_FUNDOS ;;
  *)                      corpo='{}'; codigo=404 ;;
esac
printf '%s\n%s' "$corpo" "$codigo"
FAKE
chmod +x "$tmp/curl"

falhas=0
rodar() { # nome, versão, código de /backgrounds/health, resultado esperado (0 ou 1)
  local nome=$1 versao=$2 fundos=$3 esperado=$4 obtido=0
  : > "$tmp/log"
  FAKE_LOG="$tmp/log" FAKE_VERSAO="$versao" FAKE_FUNDOS="$fundos" CURL="$tmp/curl" \
    CADERNO_URL="https://caderno.exemplo" "$raiz/scripts/fumaca.sh" >"$tmp/saida" 2>&1 || obtido=1
  if [ "$obtido" != "$esperado" ]; then
    echo "FALHOU: $nome (esperado $esperado, obtido $obtido)"; cat "$tmp/saida"; falhas=$((falhas + 1))
  else
    echo "ok: $nome"
  fi
  if grep -Eq -- '(-X|--request) *(POST|PUT|PATCH|DELETE)|(-d|--data|--data-[a-z]+|-F|--form)( |=)' "$tmp/log"; then
    echo "FALHOU: $nome fez uma requisição que não é GET"; falhas=$((falhas + 1))
  fi
}

rodar "versão esperada e fundos no ar" "26.11.3" 200 0
rodar "versão diferente" "0.27.1" 200 1
rodar "rota de fundos ausente" "26.11.3" 404 1
rodar "rota de fundos com erro" "26.11.3" 502 1
FAKE_FUNDOS_HTML=1 rodar "rota de fundos devolve a página do app (só o Memos, sem a API de fundos)" "26.11.3" 200 1

if CADERNO_URL="" "$raiz/scripts/fumaca.sh" >/dev/null 2>&1; then
  echo "FALHOU: sem CADERNO_URL deveria falhar"; falhas=$((falhas + 1))
else
  echo "ok: sem CADERNO_URL falha"
fi

if [ "$falhas" -ne 0 ]; then
  echo "$falhas falha(s)"
  exit 1
fi
echo "todos os testes passaram"
