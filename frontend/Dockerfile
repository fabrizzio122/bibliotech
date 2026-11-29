# ==========================================================
# BiblioTech · Frontend Angular · Dockerfile multi-stage
# Etapa 1 compila con Node; etapa 2 sirve los archivos estáticos con Nginx.
# ==========================================================

# ---------- Etapa 1: compilación ----------
FROM node:22-alpine AS build
WORKDIR /app

# Dependencias primero: esta capa se reutiliza mientras package*.json no cambie
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund

COPY . .
RUN npx ng build --configuration production

# ---------- Etapa 2: ejecución ----------
FROM nginx:1.27-alpine

# Nginx sirve Angular y reenvía /api al contenedor del backend (mismo origen: sin CORS)
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

EXPOSE 80
HEALTHCHECK --interval=15s --timeout=5s --retries=5 \
  CMD wget -qO- http://localhost/ > /dev/null || exit 1
