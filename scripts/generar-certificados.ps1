# Genera el certificado HTTPS local en .\certs (la carpeta certs/ está en .gitignore).
# Opción 1 (recomendada, el navegador muestra el candado): mkcert
#   winget install FiloSottile.mkcert
# Opción 2 (sin instalar nada, el navegador advertirá): OpenSSL dentro de Docker
New-Item -ItemType Directory -Force -Path certs | Out-Null
if (Get-Command mkcert -ErrorAction SilentlyContinue) {
    mkcert -install
    mkcert -key-file certs/localhost-key.pem -cert-file certs/localhost.pem localhost 127.0.0.1
} else {
    docker run --rm -v "${PWD}/certs:/certs" alpine/openssl req -x509 -nodes -days 365 -newkey rsa:2048 `
        -keyout /certs/localhost-key.pem -out /certs/localhost.pem -subj "/CN=localhost" `
        -addext "subjectAltName=DNS:localhost,IP:127.0.0.1"
}
Write-Host "Certificado creado en certs/ (no se sube a Git)."
