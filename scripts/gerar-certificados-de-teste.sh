#!/usr/bin/env bash
# Gera os certificados SÓ DE TESTE usados pelos testes de confiança do cliente
# (app/src/test/resources/tls/): uma CA própria, um certificado de servidor para
# 127.0.0.1 assinado por ela e uma segunda CA sem relação. Nada disso protege
# coisa alguma; a chave do servidor de teste é pública de propósito.
set -euo pipefail
destino="$(cd "$(dirname "$0")/.." && pwd)/app/src/test/resources/tls"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$destino"
cd "$tmp"
dias=36500

openssl req -x509 -newkey rsa:2048 -nodes -keyout ca.key -out ca.pem -days $dias -subj "/CN=Caderno CA de teste"
openssl req -x509 -newkey rsa:2048 -nodes -keyout outra.key -out outra-ca.pem -days $dias -subj "/CN=Outra CA de teste"
openssl req -newkey rsa:2048 -nodes -keyout servidor.key -out servidor.csr -subj "/CN=127.0.0.1"
printf 'subjectAltName=IP:127.0.0.1,DNS:localhost\nbasicConstraints=CA:FALSE\nextendedKeyUsage=serverAuth\n' > ext.cnf
openssl x509 -req -in servidor.csr -CA ca.pem -CAkey ca.key -CAcreateserial -out servidor.pem -days $dias -extfile ext.cnf
openssl pkcs12 -export -in servidor.pem -inkey servidor.key -certfile ca.pem -out servidor.p12 -passout pass:teste
openssl x509 -in ca.pem -outform der -out ca.der

cp ca.pem ca.der outra-ca.pem servidor.p12 "$destino/"
echo "certificados de teste gravados em $destino"
