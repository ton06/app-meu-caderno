#!/usr/bin/env bash
# Assistente: identidade do CI na tailnet e segredos do repositório.
#
# Conduz o dono pelo que só ele pode fazer no console do Tailscale (tag, ACL e
# trust credential OIDC) e grava os segredos que o job "fumaca" do
# .github/workflows/ci.yml lê. Nenhum valor fica no git nem nos logs públicos.
# Leva uns 10 minutos.
#
# Pode ser interrompido: ao rodar de novo, pula as etapas que já têm os segredos
# gravados. Para refazer tudo: scripts/assistente-tailscale.sh --refazer
set -euo pipefail

repo=${REPO:-ton06/app-meu-caderno}
refazer=${1:-}
total=5
tag=""

titulo() { printf '\n\033[1;34m== Etapa %s de %s: %s\033[0m\n' "$1" "$total" "$2"; }
abrir() { command -v xdg-open >/dev/null 2>&1 && xdg-open "$1" >/dev/null 2>&1 || true; printf '   \033[4m%s\033[0m\n' "$1"; }
confirmar() {
  local r
  while true; do
    read -rp "$1 [s/N] " r
    case "$r" in [sS]) return 0 ;; *) echo "   Tudo bem, faça com calma e responda s quando concluir." ;; esac
  done
}
perguntar() { local r; read -rp "$1: " r; [ -n "$r" ] || { echo "   valor obrigatório" >&2; perguntar "$1"; return; }; printf '%s' "$r"; }
# O Tailscale exige o prefixo: "ci-algo" vira "tag:ci-algo".
com_prefixo() { case "$1" in tag:*) printf '%s' "$1" ;; *) printf 'tag:%s' "$1" ;; esac; }
guardar() { printf '%s' "$2" | gh secret set "$1" -R "$repo"; }
# Verdadeiro quando falta algum dos segredos (ou com --refazer).
falta() {
  local nome
  [ "$refazer" = "--refazer" ] && return 0
  for nome in "$@"; do grep -qx "$nome" <<<"$gravados" || return 0; done
  return 1
}
# Um segredo não pode ser lido de volta; se a tag não é conhecida, pergunta.
saber_tag() { [ -n "$tag" ] || tag=$(com_prefixo "$(perguntar "   Tag do CI já cadastrada no Tailscale")"); }

command -v gh >/dev/null || { echo "erro: instale o gh (GitHub CLI)"; exit 1; }
gh auth status >/dev/null 2>&1 || { echo "erro: rode 'gh auth login' antes"; exit 1; }

# Versões antigas gravavam variáveis, que aparecem nos logs públicos do Actions.
variaveis=$(gh variable list -R "$repo" --json name --jq '.[].name')
for nome in TS_TAGS TS_OAUTH_CLIENT_ID TS_AUDIENCE CADERNO_URL; do
  if grep -qx "$nome" <<<"$variaveis"; then
    valor=$(gh variable get "$nome" -R "$repo")
    if [ "$nome" = TS_TAGS ]; then valor=$(com_prefixo "$valor"); tag=$valor; fi
    guardar "$nome" "$valor"
    gh variable delete "$nome" -R "$repo"
    echo "$nome: passou de variável para segredo."
  fi
done
gravados=$(gh secret list -R "$repo" --json name --jq '.[].name')

echo "Este assistente prepara o teste de fumaça do CI. Você vai precisar de:"
echo " - acesso de administrador ao console do Tailscale;"
echo " - o IP do servidor do Caderno na tailnet (rode 'tailscale ip -4' nele);"
echo " - o endereço HTTPS do Caderno no homelab e o arquivo PEM da CA do Caddy."

if falta TS_TAGS; then
  titulo 1 "tag do CI"
  echo "   Escolha um nome de tag só para o CI deste app (ex.: tag:ci-algo). Não reutilize a tag de deploy do homelab."
  tag=$(com_prefixo "$(perguntar "   Tag")")
  echo "   No console, em Access controls, acrescente em tagOwners:"
  printf '\n     "%s": ["autogroup:admin"],\n\n' "$tag"
  abrir "https://login.tailscale.com/admin/acls"
  confirmar "   Salvou a política com a tag?"
  guardar TS_TAGS "$tag"
fi

if falta CADERNO_IP; then
  titulo 2 "servidor e ACL mínima"
  saber_tag
  ip=$(perguntar "   IP do servidor do Caderno na tailnet (100.x.y.z)")
  [[ "$ip" =~ ^100\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}$ ]] || { echo "   use o IP do Tailscale, que começa com 100."; exit 1; }
  echo "   A tag precisa alcançar só a porta 443 desse servidor. A regra na política:"
  printf '\n     {"action": "accept", "src": ["%s"], "dst": ["%s:443"]},\n\n' "$tag" "$ip"
  echo "   (Em políticas com \"grants\": {\"src\": [\"$tag\"], \"dst\": [\"$ip\"], \"ip\": [\"tcp:443\"]}.)"
  echo "   O teste liga o nome do Caderno direto a esse IP, então a porta 53 (DNS) não é necessária."
  abrir "https://login.tailscale.com/admin/acls"
  confirmar "   Salvou a regra?"
  guardar CADERNO_IP "$ip"
fi

if falta TS_OAUTH_CLIENT_ID TS_AUDIENCE; then
  titulo 3 "trust credential OIDC do GitHub"
  saber_tag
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
  echo "     - escopo: Auth Keys com Write; o campo de tags aparece dentro dele: $tag"
  abrir "https://login.tailscale.com/admin/settings"
  confirmar "   Criou a credencial e está vendo o client ID e o audience?"
  cliente=$(perguntar "   Client ID")
  audiencia=$(perguntar "   Audience")
  guardar TS_OAUTH_CLIENT_ID "$cliente"
  guardar TS_AUDIENCE "$audiencia"
fi

if falta CADERNO_URL; then
  titulo 4 "endereço do Caderno"
  url=$(perguntar "   Endereço HTTPS do Caderno, como o navegador do celular usa (https://...)")
  case "$url" in https://*) ;; *) echo "   o endereço precisa começar com https://"; exit 1 ;; esac
  guardar CADERNO_URL "$url"
fi

if falta CADERNO_CA_PEM; then
  titulo 5 "CA do Caddy"
  pem=$(perguntar "   Caminho do arquivo PEM da CA do Caddy")
  grep -q "BEGIN CERTIFICATE" "$pem" || { echo "   o arquivo não parece um certificado PEM"; exit 1; }
  if grep -q "PRIVATE KEY" "$pem"; then echo "   o arquivo contém uma CHAVE PRIVADA; use só o certificado"; exit 1; fi
  gh secret set CADERNO_CA_PEM -R "$repo" < "$pem"
fi

printf '\n\033[1;32mConfiguração concluída.\033[0m Segredos no repositório:\n'
gh secret list -R "$repo" --json name --jq '.[].name' | grep -E '^(TS_|CADERNO_(URL|IP|CA_PEM)$)' || true
echo "Próximo passo: rode o workflow 'ci' na main (Actions → ci → Run workflow) e confira o job 'fumaca'."
