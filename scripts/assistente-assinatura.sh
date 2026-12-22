#!/usr/bin/env bash
# Assistente: chave de assinatura das Releases (spec 09).
#
# Gera a chave fora do repositório (ou usa uma que você já tem) e grava os
# segredos que o .github/workflows/publicar.yml lê. Nada vai para o git; a senha
# não aparece na tela. Leva uns 5 minutos.
#
# IMPORTANTE: sem esta mesma chave o Android recusa as atualizações do app.
set -euo pipefail

repo=${REPO:-ton06/app-meu-caderno}
raiz=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
pasta=${CADERNO_CHAVE_DIR:-${XDG_DATA_HOME:-$HOME/.local/share}/caderno-android}
chave="$pasta/caderno.p12"
arquivo_senha="$pasta/caderno.senha"
total=4

titulo() { printf '\n\033[1;34m== Etapa %s de %s: %s\033[0m\n' "$1" "$total" "$2"; }
confirmar() {
  local r
  while true; do
    read -rp "$1 [s/N] " r
    case "$r" in [sS]) return 0 ;; *) echo "   Tudo bem, faça com calma e responda s quando concluir." ;; esac
  done
}

command -v gh >/dev/null || { echo "erro: instale o gh (GitHub CLI)"; exit 1; }
gh auth status >/dev/null 2>&1 || { echo "erro: rode 'gh auth login' antes"; exit 1; }

# keytool do JDK local ou, na falta dele, o da imagem de build do projeto.
keytool_() {
  if command -v keytool >/dev/null 2>&1; then
    keytool "$@"
  else
    local motor=${CONTAINER:-podman} imagem
    imagem=$("$raiz/scripts/gradle.sh" --imagem)
    "$motor" image inspect "$imagem" >/dev/null 2>&1 || "$raiz/scripts/gradle.sh" --version >/dev/null </dev/null
    # Sem -i: o keytool lê a senha do arquivo, e a entrada fica para as perguntas.
    "$motor" run --rm -v "$pasta:$pasta:z" --userns=keep-id "$imagem" keytool "$@"
  fi
}

echo "Este assistente prepara a assinatura do APK publicado nas Releases."
echo "A chave fica em: $chave"

titulo 1 "chave"
mkdir -p "$pasta"
chmod 700 "$pasta"
if [ -f "$chave" ] && [ -f "$arquivo_senha" ]; then
  echo "   Já existe uma chave nessa pasta; ela será usada."
else
  echo "   Se você já publicou o app com outra chave, interrompa (Ctrl+C), copie"
  echo "   a chave PKCS12 para $chave e a senha para $arquivo_senha, e rode de novo."
  confirmar "   Gerar uma chave nova?"
  umask 077
  openssl rand -base64 33 | tr -d '\n/+=' > "$arquivo_senha"
  keytool_ -genkeypair -storetype pkcs12 -keystore "$chave" -alias caderno \
    -storepass:file "$arquivo_senha" -keyalg RSA -keysize 4096 -validity 10000 \
    -dname "CN=Caderno Android" >/dev/null
  echo "   Chave criada."
fi
chmod 600 "$chave" "$arquivo_senha"
alias_=$(keytool_ -list -storetype pkcs12 -keystore "$chave" -storepass:file "$arquivo_senha" \
  | awk -F, '/PrivateKeyEntry/ && !feito {print $1; feito = 1}')
[ -n "$alias_" ] || { echo "erro: a chave não tem uma entrada de chave privada"; exit 1; }
echo "   Alias: $alias_"
echo "   Impressão digital (SHA-256) do certificado, para conferir APKs:"
keytool_ -list -v -storetype pkcs12 -keystore "$chave" -storepass:file "$arquivo_senha" -alias "$alias_" \
  | awk '/SHA256:/ && !feito {print "     " $2; feito = 1}'

titulo 2 "segredos do repositório"
base64 -w0 "$chave" | gh secret set CADERNO_KEYSTORE_BASE64 -R "$repo"
gh secret set CADERNO_KEYSTORE_SENHA -R "$repo" < "$arquivo_senha"
printf '%s' "$alias_" | gh secret set CADERNO_KEYSTORE_ALIAS -R "$repo"
echo "   Segredos gravados em $repo."

titulo 3 "cópia de segurança"
echo "   Guarde os dois arquivos abaixo num gerenciador de senhas ou num backup fora deste computador:"
echo "     $chave"
echo "     $arquivo_senha"
echo "   Sem eles, o Android recusa as atualizações do app: seria preciso desinstalar, e as notas"
echo "   que estão só no aparelho, ou ainda pendentes de envio, se perderiam."
confirmar "   Fez a cópia de segurança?"

titulo 4 "publicar"
echo "   Para publicar uma versão, crie a tag na main e envie:"
echo "     git switch main && git pull"
echo "     git tag v0.1.0 && git push origin v0.1.0"
echo "   O workflow \"publicar\" cria a Release com o APK e o SHA-256."
echo
echo "Pronto."
