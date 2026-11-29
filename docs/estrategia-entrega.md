# Estrategia de entrega · BiblioTech

## Versionado semántico

`MAYOR.MENOR.PARCHE` (v1.0.0 → v1.0.1 → v1.1.0): parche = corrección, menor = función nueva compatible, mayor = cambio incompatible (por ejemplo, la migración a Spring Boot 4).

| Disparador | Imágenes publicadas en GHCR |
|---|---|
| Etiqueta `v1.0.1` | `ghcr.io/fabrizzio122/bibliotech-backend:1.0.1` y `:latest`, igual para `-frontend` |
| Push a `main` (merge de un PR) | `:sha-<commit>` y `:main` (versión candidata) |

Cada versión queda publicada de forma inmutable, y por eso se puede volver atrás sin recompilar.

## Estrategia elegida: **blue-green**

| Criterio | Rolling | **Blue-green** | Canary |
|---|---|---|---|
| Requisito | Varias réplicas y orquestador | Dos versiones y un proxy | Proxy que reparte porcentajes y métricas por versión |
| Rollback | Requiere coordinación | **Inmediato: cambiar una línea y recargar** | Retirar el tráfico |
| Riesgo para los usuarios | Conviven versiones mezcladas | Ninguno hasta el cambio; todos ven la misma versión | Un % de usuarios prueba la versión nueva |
| Complejidad con Docker Compose | Compose no lo hace solo | **Media (se implementa con Nginx)** | Alta |

**Por qué blue-green para BiblioTech:**
- La usan cientos de estudiantes en horarios concentrados, y un préstamo a medias es un error visible. Blue-green permite probar *green* completa (con la misma base) antes de que reciba tráfico, y el cambio es atómico.
- El rollback tarda menos de un segundo (`nginx -s reload`) y no hace falta reconstruir nada.
- Rolling exige varias réplicas y un orquestador (Kubernetes o Swarm) que BiblioTech no tiene. Canary necesita métricas por versión para decidir y aporta poco con un solo equipo de desarrollo.

**Limitación:** blue-green duplica solo el frontend. El backend y la base son compartidos, así que los cambios de esquema deben ser compatibles hacia atrás (migraciones aditivas).

## Cómo se ejecuta

```powershell
# 1) Desplegar con las dos versiones vivas (blue = 1.0.0, green = 1.0.1)
docker compose -f docker-compose.release.yml -f docker-compose.bluegreen.yml up -d
# 2) Probar green internamente y pasarle el tráfico
.\scripts\cambiar-color.ps1 green      # https://localhost muestra "BiblioTech v1.0.1"
# 3) ROLLBACK si algo falla: volver a blue
.\scripts\cambiar-color.ps1 blue
```

La cabecera `X-Color-Activo` de cada respuesta indica qué versión atendió.

## Rollback sin blue-green (actualización convencional)

```powershell
# en .env: VERSION=1.0.1  →  VERSION=1.0.0
docker compose -f docker-compose.release.yml up -d   # recrea solo los contenedores que cambian
```

Compose detiene y recrea el contenedor, así que hay una interrupción breve: esto **no** es rolling.

## Secretos y perfiles

| Qué | Dónde vive | En el repositorio |
|---|---|---|
| Contraseña de la base (`DB_PASSWORD`) | `.env` local y GitHub Secrets | No (solo `.env.example` sin valores reales) |
| Token de SonarCloud (`SONAR_TOKEN`) | GitHub Secrets | No |
| Token para publicar en GHCR | `GITHUB_TOKEN` temporal que crea GitHub en cada ejecución | No |
| Certificado y llave TLS (`certs/*.pem`) | Se generan en cada equipo con `scripts/generar-certificados` | No (`certs/` en `.gitignore`) |
| Perfil activo (`SPRING_PROFILE`) | `.env` / variable de entorno | Sí (es configuración, no secreto) |

| Propiedad | dev | prod |
|---|---|---|
| `spring.jpa.show-sql` | true | false |
| `spring.jpa.hibernate.ddl-auto` | update (ajusta el esquema) | validate (exige `database/init.sql`) |
| Consola H2 | habilitada | deshabilitada |
| Logs | DEBUG de BiblioTech | WARN general |
| Datos de demostración | Los carga `DatosIniciales` | Los carga `init.sql` |
