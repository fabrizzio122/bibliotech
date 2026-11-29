# Seguridad · Escaneo de dependencias

**Herramientas:** Trivy 0.76 (backend: escaneo del JAR, que contiene todas las dependencias) y `npm audit` (frontend, solo dependencias de producción). Ambas corren en el job **Seguridad** de `ci.yml` en cada push y PR.
Relación con OWASP Top 10: **A06:2021 · Componentes vulnerables y desactualizados**.

## Backend · primer escaneo: 22 vulnerabilidades (7 críticas, 7 altas, 8 medias)

| Dependencia | Versión | Hallazgos | Acción |
|---|---|---|---|
| jackson-core | 2.21.4 | 2 high | Actualizado a 2.21.9 (`jackson-bom.version`) |
| jackson-databind | 2.21.4 | 3 high, 6 medium | Actualizado a 2.21.9 (`jackson-bom.version`) |
| log4j-api | 2.24.3 | 1 medium | Actualizado a 2.25.5 (`log4j2.version`) |
| tomcat-embed-core | 10.1.55 | 5 critical, 1 high, 1 medium | Actualizado a 10.1.62 (`tomcat.version`) |
| postgresql | 42.7.11 | 1 high | Actualizado a 42.7.15 (`postgresql.version`) |
| spring-webmvc | 6.2.19 | 2 critical | Riesgo aceptado (no se usa la función afectada); migrar a Spring Boot 4 |

**Después de la acción:** 0 vulnerabilidades pendientes. Quedan 2 aceptadas, registradas en `.trivyignore` con su justificación. Las 56 pruebas del backend siguen en verde y la cobertura JaCoCo se mantiene.

### Riesgos aceptados (Spring WebMVC 6.2.19)

| CVE | Condición para explotarla | ¿Aplica a BiblioTech? |
|---|---|---|
| CVE-2026-47884 | Usar `XsltView` con un mapeo `/**` que renderiza vistas | No: solo hay `@RestController` que devuelven JSON |
| CVE-2026-47890 | Server-Sent Events con fragmentos de vista | No: no se usa SSE |

El parche existe solo en Spring Framework 7.0.9 (Spring Boot 4). Migrar es un cambio mayor, así que se planifica para una versión 2.0.0 y se revisa en cada escaneo.

## Frontend · npm audit (dependencias de producción): 7 avisos (4 altos, 3 moderados)

Todos son de Angular 19.2.25, que ya es la última versión de la línea 19. Se corrigen solo en Angular 22, un salto de tres versiones mayores. Ningún aviso aplica a BiblioTech:

| Aviso | Afecta a | ¿Lo usa BiblioTech? |
|---|---|---|
| DoS en `formatDate` | Pipe `date` / `formatDate` | No |
| Caché `HttpTransferCache` / hidratación | Server-Side Rendering e hidratación | No (sin SSR) |
| XSS en enlace bidireccional e i18n | `[( )]` con propiedades sensibles, i18n | No (formularios reactivos, sin i18n) |
| DoS del router en SSR | Server-Side Rendering | No |

**Acción:** riesgo aceptado y documentado, con la migración a Angular 22 planificada para la versión 2.0.0. Los avisos de herramientas de desarrollo (Cypress, Newman, Karma) no llegan a la imagen de producción, porque el Dockerfile multi-stage solo copia los archivos compilados.

## Otras medidas de seguridad del pipeline

- Contraseñas solo en `.env` (ignorado por Git) y en **GitHub Secrets** (`DB_PASSWORD`, `SONAR_TOKEN`). En el repositorio solo está `.env.example`.
- Las imágenes corren con un usuario sin privilegios (`USER bibliotech`), y el backend no expone el puerto 8080 en el despliegue: solo es accesible a través del proxy.
- HTTPS con TLS 1.2/1.3, redirección automática de HTTP a HTTPS y cabeceras `X-Content-Type-Options`, `X-Frame-Options` y `Referrer-Policy`.
- Perfil `prod`: no muestra SQL, `ddl-auto=validate`, consola H2 desactivada y sin trazas de error en las respuestas.
