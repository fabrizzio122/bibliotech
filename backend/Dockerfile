# ==========================================================
# BiblioTech · Backend Spring Boot · Dockerfile multi-stage
# Etapa 1 compila con Maven + JDK; etapa 2 solo ejecuta con un JRE liviano.
# ==========================================================

# ---------- Etapa 1: compilación ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Primero solo el pom.xml: Docker reutiliza esta capa (dependencias) mientras el pom no cambie
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Luego el código fuente y el empaquetado (las pruebas ya corren en CI con mvn verify)
COPY src ./src
RUN mvn -B -q package -DskipTests -Djacoco.skip=true

# ---------- Etapa 2: ejecución ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Usuario sin privilegios: el proceso no corre como root
RUN addgroup -S bibliotech && adduser -S bibliotech -G bibliotech
COPY --from=build /app/target/bibliotech-*.jar app.jar
USER bibliotech

# Perfil por defecto; docker-compose lo cambia con SPRING_PROFILES_ACTIVE.
# Zona horaria de Lima: sin ella el contenedor usa UTC y LocalDate.now() registra
# los préstamos hechos después de las 19:00 con la fecha del día siguiente.
ENV SPRING_PROFILES_ACTIVE=dev \
    TZ=America/Lima \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -Duser.timezone=America/Lima"

EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=5 \
  CMD wget -qO- http://localhost:8080/api/libros > /dev/null || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
