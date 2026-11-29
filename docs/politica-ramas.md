# Política de ramas y revisión (Git Flow)

| Rama | Para qué | Quién escribe | Protección |
|---|---|---|---|
| `main` | Código en producción. Cada merge publica y despliega (`cd.yml`) | Solo merges desde `develop` por pull request | Protegida: PR obligatorio, CI en verde, sin push directo ni force-push |
| `develop` | Integración de funciones terminadas | Merges desde `feature/*` por pull request | PR obligatorio y CI en verde |
| `feature/<tema>` | Una función o cambio (por ejemplo `feature/contenedores`) | El autor | Ninguna; se borra tras el merge |
| Etiqueta `vX.Y.Z` | Versión publicada en GHCR | Se crea sobre `main` | — |

## Flujo

1. `git switch develop && git pull` → `git switch -c feature/<tema>`
2. Commits pequeños con mensaje en imperativo ("Agrega Dockerfile del backend").
3. Push y **pull request hacia `develop`**: el workflow **CI** se ejecuta solo.
4. Revisión de código y merge con **"Create a merge commit"**, para conservar el historial de la rama.
5. Cuando `develop` está estable: PR de `develop` hacia `main`. El merge dispara **CD**.
6. Versión: `git tag v1.0.0 && git push origin v1.0.0` publica las imágenes `1.0.0`.

## Criterios para aprobar un PR

- [ ] El CI está en verde: backend, frontend, E2E/API, SonarCloud (quality gate aprobado) y seguridad.
- [ ] La cobertura JaCoCo sigue en 80 % o más y no se borró ni se desactivó ninguna prueba.
- [ ] No hay secretos en el diff (contraseñas, tokens, `.env`, `certs/`).
- [ ] El cambio hace una sola cosa y coincide con el título del PR.
- [ ] Si cambia la configuración (Dockerfile, Compose, workflows), se probó en local con `docker compose up -d --build`.
- [ ] El revisor deja al menos un comentario concreto (una pregunta, una mejora o una confirmación de lo que probó).

## Configuración en GitHub (Settings → Branches → Add rule)

- Branch name pattern: `main` (y otra regla para `develop`)
- ✅ Require a pull request before merging
- ✅ Require status checks to pass: `Backend · mvn verify + JaCoCo`, `Frontend · ng test + build`
- ✅ Do not allow bypassing the above settings

## Lección aprendida

GitHub no genera eventos de push cuando se suben más de 3 ramas en un solo `git push`: el CI no se ejecutó. Las ramas se suben de a una (o se dispara el CI con un commit o un PR).
