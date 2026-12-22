#!/usr/bin/env bash
# Teste de fumaça somente leitura contra o servidor do Caderno.
#
# Confere que o Memos responde com a versão esperada da API e que a rota da
# galeria de fundos existe. Só faz requisições GET a endpoints públicos.
#
# Variáveis:
#   CADERNO_URL      endereço base do Caderno (obrigatória; vem de segredo no CI)
#   CADERNO_IP       IP do servidor na tailnet; dispensa o DNS (opcional)
#   CADERNO_CA_FILE  arquivo PEM da CA que assina o servidor (opcional)
#   VERSAO_ESPERADA  prefixo da versão do Memos (padrão: 26.11.)
set -euo pipefail

url=${CADERNO_URL:-}
versao_esperada=${VERSAO_ESPERADA:-26.11.}
curl_bin=${CURL:-curl}
[ -n "$url" ] || { echo "erro: defina CADERNO_URL" >&2; exit 1; }
url=${url%/}

opcoes=(-sS -G --max-time 15 -w '\n%{http_code}')
[ -n "${CADERNO_CA_FILE:-}" ] && opcoes+=(--cacert "$CADERNO_CA_FILE")
if [ -n "${CADERNO_IP:-}" ]; then
  # Um nome da rede de casa resolve para o IP da LAN, fora do alcance do runner.
  # O nome continua na URL, então o certificado é conferido normalmente.
  servidor=${url#https://}
  servidor=${servidor%%/*}
  case "$servidor" in *:*) ;; *) servidor="$servidor:443" ;; esac
  opcoes+=(--resolve "$servidor:$CADERNO_IP")
fi

# Imprime o corpo e devolve o código HTTP na última linha.
obter() { "$curl_bin" "${opcoes[@]}" "$url$1"; }

resposta=$(obter /api/instance/profile)
codigo=${resposta##*$'\n'}
corpo=${resposta%$'\n'*}
[ "$codigo" = "200" ] || { echo "erro: /api/instance/profile respondeu $codigo" >&2; exit 1; }
versao=$(printf '%s' "$corpo" | python3 -c 'import json,sys; print(json.load(sys.stdin).get("version",""))')
case "$versao" in
  "$versao_esperada"*) echo "ok: Memos $versao" ;;
  *) echo "erro: Memos $versao, esperado $versao_esperada*" >&2; exit 1 ;;
esac

resposta=$(obter /backgrounds/health)
codigo=${resposta##*$'\n'}
corpo=${resposta%$'\n'*}
[ "$codigo" = "200" ] || { echo "erro: /backgrounds/health respondeu $codigo" >&2; exit 1; }
# O Memos devolve a própria página para rotas desconhecidas, com 200; só a API
# de fundos responde {"status": "ok"}.
estado=$(printf '%s' "$corpo" | python3 -c 'import json,sys
try: print(json.load(sys.stdin).get("status",""))
except ValueError: print("")')
[ "$estado" = "ok" ] || { echo "erro: /backgrounds/health não é a API de fundos" >&2; exit 1; }
echo "ok: galeria de fundos no ar"
