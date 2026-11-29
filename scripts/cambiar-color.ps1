# Uso: .\scripts\cambiar-color.ps1 green   |   .\scripts\cambiar-color.ps1 blue
param([Parameter(Mandatory=$true)][ValidateSet("blue","green")][string]$color)
$linea = "set `$color_activo frontend-$color;"
Set-Content -Path proxy/color/activo.conf -Value "# Color activo del blue-green`n$linea" -Encoding ascii
docker compose -f docker-compose.release.yml -f docker-compose.bluegreen.yml exec proxy nginx -s reload
Write-Host "Tráfico enviado a frontend-$color"
