#!/bin/sh
# Uso: ./scripts/cambiar-color.sh green | blue
[ "$1" = "blue" ] || [ "$1" = "green" ] || { echo "Uso: $0 blue|green"; exit 1; }
printf '# Color activo del blue-green\nset $color_activo frontend-%s;\n' "$1" > proxy/color/activo.conf
docker compose -f docker-compose.release.yml -f docker-compose.bluegreen.yml exec proxy nginx -s reload
echo "Tráfico enviado a frontend-$1"
