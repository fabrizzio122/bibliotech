# BiblioTech · Estrategia integral de pruebas (Producto Académico U1)

Sistema de préstamos de biblioteca con su estrategia de pruebas completa:
JUnit 5, camino básico, Mockito, JaCoCo, `@WebMvcTest`, `@SpringBootTest`, Angular (TestBed + HttpTestingController), Cypress y Postman/Newman.

## Entorno

| Herramienta | Versión usada |
|---|---|
| Java (JDK) | 17 o superior (probado con 21) |
| Maven | 3.9 (o el wrapper incluido: `mvnw` / `mvnw.cmd`, que lo descarga solo) |
| Spring Boot | 3.5.16 |
| PostgreSQL | 16 (perfil `postgres`) · H2 en memoria por defecto y para pruebas |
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

- **PostgreSQL (stack del curso):** `docker compose up -d` (o una instalación local con usuario/clave `postgres` y base `bibliotech`) y luego
  `mvn spring-boot:run -Dspring-boot.run.profiles=postgres`. Hibernate crea las tablas `libros`, `estudiantes` y `prestamos` con las columnas `isbn` y `dni` únicas.
- **H2 en memoria:** perfil por defecto (sin instalar nada) y base aislada para las pruebas (`application-test.properties`).

## Sesión 1 · Casos de prueba de RN-01

`docs/casos_prueba_RN01.xlsx` contiene el plan de pruebas (ID, requerimiento, descripción, precondición, datos, pasos,
resultado esperado/obtenido, estado) con los casos CP01–CP06 de la Sesión 1 (978001 · Programación Java · Juan Pérez · 5)
y la relación con CA-01…CA-07. Cada caso está automatizado: `LibroValidadorTest` (CP01, CP02, CP04, CP05, CP06) y
`RegistroServiciosTest.cp03_isbnDuplicado` (CP03).
