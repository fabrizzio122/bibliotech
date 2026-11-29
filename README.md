# BiblioTech · Pruebas (U1) y pipeline CI/CD con contenedores (U2)

Sistema de préstamos de biblioteca con su estrategia de pruebas completa:
JUnit 5, camino básico, Mockito, JaCoCo, `@WebMvcTest`, `@SpringBootTest`, Angular (TestBed + HttpTestingController), Cypress y Postman/Newman.

## Entorno

| Herramienta | Versión usada |
|---|---|
| Java (JDK) | 17 o superior (probado con 21) |
| Maven | 3.9 (o el wrapper incluido: `mvnw` / `mvnw.cmd`, que lo descarga solo) |
| Spring Boot | 3.5.16 |
| PostgreSQL | 17 en Docker (`db`) · H2 en memoria sin Docker y en las pruebas |
| Docker Desktop | con Docker Compose v2 (Unidad 2) |
| Node.js / npm | 20 o 22 / 10 |
| Angular | 19.2 (Karma + Jasmine) |
| Cypress | 15 |
| Newman | 6 |
| Google Chrome | para `ng test` (modo headless) |

## Estructura

```
bibliotech/
├── backend/        Spring Boot (controller, service, repository, model, exception)
│   └── src/test/java/pe/edu/upeu/bibliotech/
│       ├── unitarias/    JUnit 5 (CP01–CP06, RN-02) + camino básico
│       ├── mockito/      PrestamoService con @Mock / @InjectMocks
│       └── integracion/  @WebMvcTest y @SpringBootTest (*IT.java)
├── frontend/       Angular: libros/ (Pantalla 1) y prestamos/ (Pantalla 2) con *.spec.ts
├── e2e/            Cypress: 3 flujos
├── postman/        coleccion.json y entorno.json
├── docs/           informe, grafos de flujo, capturas y evidencias
└── README.md
```

> Los paquetes Java siguen la convención `pe.edu.upeu.bibliotech.*` para que `@SpringBootTest` y
> `@WebMvcTest` encuentren la clase principal; las carpetas `unitarias/`, `mockito/` e `integracion/`
> están dentro de ese paquete.

## Cómo ejecutar

```bash
# 1) Backend (puerto 8080) — carga libros y estudiantes de ejemplo
cd backend
mvn spring-boot:run

# 2) Frontend (puerto 4200) — /api se redirige al backend con proxy.conf.json
cd frontend
npm install
npx ng serve            # http://localhost:4200/libros y /prestamos

# 3) Herramientas E2E y API (en la raíz del repositorio)
npm install
```

## Comandos de revisión

> ¿No tienes Maven instalado? En `backend/` usa `mvnw.cmd test` / `mvnw.cmd verify` (Windows)
> o `./mvnw test` / `./mvnw verify` (Linux/Mac): descarga Maven 3.9.11 la primera vez.

| Comando (carpeta) | Qué comprueba | Resultado obtenido |
|---|---|---|
| `mvn test` (backend) | Unitarias, camino básico y Mockito | 43 pruebas en verde |
| `mvn verify` (backend) | Integración (`*IT`) + reporte y umbral JaCoCo 80 % | 13 pruebas en verde · 98,2 % de líneas |
| `ng test --watch=false --code-coverage` (frontend) | Pruebas Angular | 23 pruebas en verde · 98,8 % de líneas |
| `npx cypress run` (raíz, con backend y frontend levantados) | 3 flujos E2E | 5 pruebas en verde |
| `newman run postman/coleccion.json` (raíz, con backend levantado) | API | 15 requests · 34 aserciones en verde |

Reporte JaCoCo: `backend/target/site/jacoco/index.html` ·
Cobertura Angular: `frontend/coverage/frontend/index.html`.

## API

| Método | Ruta | Respuesta | Regla |
|---|---|---|---|
| GET | `/api/libros` | 200 lista con `estado` calculado | RN-01 |
| GET | `/api/libros/{id}` | 200 · 404 | RN-01 |
| POST | `/api/libros` | 201 · 400 dato inválido · 409 ISBN repetido | RN-01 |
| GET / POST | `/api/estudiantes` | 201 con estado ACTIVO · 400 · 409 DNI repetido | RN-02 |
| GET / POST | `/api/prestamos` | 201 · 400 regla incumplida · 404 libro inexistente | RN-03 |
| PUT | `/api/prestamos/{id}/devolucion` | 200 · 400 ya devuelto · 404 inexistente | RN-04 |

Los errores responden `{"mensaje": "..."}`.

## Base de datos

- **Sin Docker:** sin perfil activo se usa H2 en memoria (no hay que instalar nada); las pruebas también usan H2.
- **Con Docker:** PostgreSQL 17 en el contenedor `db`. `database/init.sql` crea las tablas y los datos de prueba (obligatorio para el perfil `prod`).

## Sesión 1 · Casos de prueba de RN-01

`docs/casos_prueba_RN01.xlsx` contiene el plan de pruebas (ID, requerimiento, descripción, precondición, datos, pasos,
resultado esperado/obtenido, estado) con los casos CP01–CP06 de la Sesión 1 (978001 · Programación Java · Juan Pérez · 5)
y la relación con CA-01…CA-07. Cada caso está automatizado: `LibroValidadorTest` (CP01, CP02, CP04, CP05, CP06) y
`RegistroServiciosTest.cp03_isbnDuplicado` (CP03).

## Unidad 2 · Pipeline CI/CD y contenedores

| Pieza | Archivo | Qué hace |
|---|---|---|
| Integración continua | `.github/workflows/ci.yml` | En cada push y PR: `mvn verify`, `ng test`, Cypress, Newman, SonarCloud (quality gate) y escaneo de dependencias, con caché de Maven y npm |
| Entrega continua | `.github/workflows/cd.yml` | Etiqueta `vX.Y.Z` o merge a `main`: pruebas → imágenes en GHCR → despliegue HTTPS y verificación |
| Contenedores | `backend/Dockerfile`, `frontend/Dockerfile` | Multi-stage: compila (Maven / Node) y ejecuta (JRE / Nginx) |
| Compose (local) | `docker-compose.yml` + `.env` | db + backend + frontend construidos desde el código |
| Compose (release) | `docker-compose.release.yml` | Las mismas piezas desde GHCR + proxy Nginx con HTTPS |
| Blue-green | `docker-compose.bluegreen.yml`, `scripts/cambiar-color.*` | Dos versiones del frontend y cambio o rollback inmediato |
| Rendimiento | `performance/` | Plan JMeter y resultados |
| Documentación | `docs/politica-ramas.md`, `docs/estrategia-entrega.md`, `docs/seguridad.md` | Git Flow, versionado, secretos, estrategia y hallazgos |

### Levantar todo en local (construyendo las imágenes)

```bash
copy .env.example .env          # Linux/Mac: cp .env.example .env  → edita DB_PASSWORD
docker compose up -d --build
docker compose ps               # db, backend y frontend: Up (healthy)
# http://localhost:4200
```

### Desplegar la versión publicada con HTTPS

```powershell
.\scripts\generar-certificados.ps1                  # crea certs/ (no se sube a Git)
docker compose -f docker-compose.release.yml pull
docker compose -f docker-compose.release.yml up -d
docker compose -f docker-compose.release.yml ps
# https://localhost   (http://localhost redirige a HTTPS)
```

Imágenes: `docker pull ghcr.io/fabrizzio122/bibliotech-backend:1.0.0` y `docker pull ghcr.io/fabrizzio122/bibliotech-frontend:1.0.0`.

### Secretos que hay que crear en GitHub (Settings → Secrets and variables → Actions)

| Secreto | Para qué |
|---|---|
| `SONAR_TOKEN` | Análisis de SonarCloud en `ci.yml` |
| `DB_PASSWORD` | Contraseña de PostgreSQL en el despliegue de `cd.yml` |
