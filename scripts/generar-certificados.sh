#!/bin/sh
# Genera el certificado HTTPS local en ./certs (la carpeta certs/ está en .gitignore).
mkdir -p certs
if command -v mkcert >/dev/null 2>&1; then
  mkcert -install
  mkcert -key-file certs/localhost-key.pem -cert-file certs/localhost.pem localhost 127.0.0.1
else
  docker run --rm -v "$PWD/certs:/certs" alpine/openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
    -keyout /certs/localhost-key.pem -out /certs/localhost.pem -subj "/CN=localhost" \
    -addext "subjectAltName=DNS:localhost,IP:127.0.0.1"
fi
echo "Certificado creado en certs/ (no se sube a Git)."
