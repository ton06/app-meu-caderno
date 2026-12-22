#!/usr/bin/env bash
# Assistente: identidade do CI na tailnet e variáveis do repositório.
#
# Conduz o dono pelo que só ele pode fazer no console do Tailscale (tag, ACL e
# trust credential OIDC) e grava as variáveis e o segredo que o job "fumaca" do
# .github/workflows/ci.yml lê. Nenhum valor fica no git: tudo vai para o GitHub
# com `gh`. Leva uns 10 minutos. Pode ser interrompido e retomado.
set -euo pipefail

repo=${REPO:-ton06/app-meu-caderno}
estado_arquivo="$(git rev-parse --git-dir)/assistente-tailscale.estado"
total=5
etapa_feita=0
[ -f "$estado_arquivo" ] && etapa_feita=$(cat "$estado_arquivo")

titulo() { printf '\n\033[1;34m== Etapa %s de %s: %s\033[0m\n' "$1" "$total" "$2"; }
abrir() { command -v xdg-open >/dev/null 2>&1 && xdg-open "$1" >/dev/null 2>&1 || true; printf '   \033[4m%s\033[0m\n' "$1"; }
confirmar() {
  local r
  while true; do
    read -rp "$1 [s/N] " r
    case "$r" in [sS]) return 0 ;; *) echo "   Tudo bem, faça com calma e responda s quando concluir." ;; esac
  done
}
concluir() { echo "$1" > "$estado_arquivo"; }
# O Tailscale exige o prefixo: "ci-algo" vira "tag:ci-algo".
com_prefixo() { case "$1" in tag:*) printf '%s' "$1" ;; *) printf 'tag:%s' "$1" ;; esac; }
perguntar() { local r; read -rp "$1: " r; [ -n "$r" ] || { echo "   valor obrigatório" >&2; perguntar "$1"; return; }; printf '%s' "$r"; }

command -v gh >/dev/null || { echo "erro: instale o gh (GitHub CLI)"; exit 1; }
gh auth status >/dev/null 2>&1 || { echo "erro: rode 'gh auth login' antes"; exit 1; }

if [ "$etapa_feita" -gt 0 ]; then
  read -rp "Continuar da etapa $((etapa_feita + 1))? [S/n] " r
  case "$r" in [nN]) etapa_feita=0; rm -f "$estado_arquivo" ;; esac
fi

echo "Este assistente prepara o teste de fumaça do CI. Você vai precisar de:"
echo " - acesso de administrador ao console do Tailscale;"
echo " - o endereço HTTPS do Caderno no homelab e o arquivo PEM da CA do Caddy."

if [ "$etapa_feita" -lt 1 ]; then
  titulo 1 "tag do CI"
  echo "   Escolha um nome de tag só para o CI deste app (ex.: tag:ci-algo). Não reutilize a tag de deploy do homelab."
  tag=$(com_prefixo "$(perguntar "   Tag")")
  echo "   Usando a tag $tag."
  echo "   No console, em Access controls, acrescente em tagOwners:"
  printf '\n     "%s": ["autogroup:admin"],\n\n' "$tag"
  abrir "https://login.tailscale.com/admin/acls"
  confirmar "   Salvou a política com a tag?"
  gh variable set TS_TAGS -R "$repo" --body "$tag"
  concluir 1
fi
tag=$(gh variable get TS_TAGS -R "$repo")
# Corrige configurações antigas, gravadas sem o prefixo.
if [ "$tag" != "$(com_prefixo "$tag")" ]; then
  tag=$(com_prefixo "$tag")
  gh variable set TS_TAGS -R "$repo" --body "$tag"
fi

if [ "$etapa_feita" -lt 2 ]; then
  titulo 2 "ACL mínima"
  host=$(perguntar "   Nome ou IP do servidor do Caderno na tailnet (sem https://)")
  echo "   Use o IP do Tailscale (100.x.y.z) ou uma tag do servidor; um nome só vale se estiver em \"hosts\"."
  echo "   Acrescente uma regra que permita a tag alcançar só o DNS (53) e o HTTPS (443) desse servidor:"
  printf '\n     {"action": "accept", "src": ["%s"], "dst": ["%s:53,443"]},\n\n' "$tag" "$host"
  echo "   (Em políticas com \"grants\", use o equivalente: src [\"$tag\"], dst [\"$host\"], ip [\"tcp:443\", \"udp:53\", \"tcp:53\"].)"
  echo "   Se o endereço do Caderno usa um nome da rede de casa (como *.lan), confira em DNS → Nameservers"
  echo "   que há um Split DNS desse domínio apontando para o DNS do servidor na tailnet."
  abrir "https://login.tailscale.com/admin/dns"
  abrir "https://login.tailscale.com/admin/acls"
  confirmar "   Salvou a regra?"
  concluir 2
fi

if [ "$etapa_feita" -lt 3 ]; then
  titulo 3 "trust credential OIDC do GitHub"
  # O subject depende da configuração OIDC do repositório: com o "subject imutável",
  # o GitHub inclui os ids numéricos da conta e do repositório.
  prefixo=$(gh api "repos/$repo/actions/oidc/customization/sub" --jq '
    if .use_default == false then "PERSONALIZADO"
    elif (.use_immutable_subject == true and (.sub_claim_prefix // "") != "") then .sub_claim_prefix
    else "" end' 2>/dev/null || true)
  if [ "$prefixo" = "PERSONALIZADO" ]; then
    echo "   erro: o repositório usa um modelo de subject OIDC personalizado; ajuste o subject à mão." >&2
    exit 1
  fi
  [ -n "$prefixo" ] || prefixo="repo:$repo"
  echo "   Em Settings, crie uma trust credential (workload identity federation) para o GitHub Actions:"
  echo "     - issuer: https://token.actions.githubusercontent.com"
  echo "     - subject: $prefixo:ref:refs/heads/main"
  echo "     - escopo: auth_keys (escrita), tags: $tag"
  abrir "https://login.tailscale.com/admin/settings"
  confirmar "   Criou a credencial e está vendo o client ID e o audience?"
  gh variable set TS_OAUTH_CLIENT_ID -R "$repo" --body "$(perguntar "   Client ID")"
  gh variable set TS_AUDIENCE -R "$repo" --body "$(perguntar "   Audience")"
  concluir 3
fi

if [ "$etapa_feita" -lt 4 ]; then
  titulo 4 "endereço do Caderno"
  url=$(perguntar "   Endereço HTTPS do Caderno, como o navegador do celular usa (https://...)")
  case "$url" in https://*) ;; *) echo "   o endereço precisa começar com https://"; exit 1 ;; esac
  gh variable set CADERNO_URL -R "$repo" --body "$url"
  concluir 4
fi

if [ "$etapa_feita" -lt 5 ]; then
  titulo 5 "CA do Caddy"
  pem=$(perguntar "   Caminho do arquivo PEM da CA do Caddy")
  grep -q "BEGIN CERTIFICATE" "$pem" || { echo "   o arquivo não parece um certificado PEM"; exit 1; }
  grep -q "PRIVATE KEY" "$pem" && { echo "   o arquivo contém uma CHAVE PRIVADA; use só o certificado"; exit 1; }
  gh secret set CADERNO_CA_PEM -R "$repo" < "$pem"
  concluir 5
fi

printf '\n\033[1;32mConfiguração concluída.\033[0m Variáveis e segredo no repositório:\n'
gh variable list -R "$repo" | grep -E '^(TS_OAUTH_CLIENT_ID|TS_AUDIENCE|TS_TAGS|CADERNO_URL)\b' || true
gh secret list -R "$repo" | grep -E '^CADERNO_CA_PEM\b' || true
echo "Próximo passo: depois do merge na main, rode o workflow 'ci' manualmente (Actions → ci → Run workflow) e confira o job 'fumaca'."
rm -f "$estado_arquivo"
