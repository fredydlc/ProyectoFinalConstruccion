# ============================================================
# SportManager - Dockerfile multi-stage
# FASE 4 (Cap. III Figura 4 - Build Docker etiquetada SHA)
# ============================================================

# --- Stage 1: build con Maven y JDK 21 ---
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /build

# Copiar solo pom.xml primero para cache de dependencias
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar codigo fuente y construir JAR
COPY src ./src
# Saltar tests en build de imagen: se ejecutan en pipeline CI previo
RUN mvn clean package -DskipTests -B \
    && mv target/sportmanager-*.jar target/app.jar

# --- Stage 2: runtime con JRE 21 ligero ---
FROM eclipse-temurin:21-jre-jammy

LABEL org.opencontainers.image.title="SportManager"
LABEL org.opencontainers.image.description="Plataforma modernizada de gestion de campeonatos - Caso 07 IS-388"
LABEL org.opencontainers.image.source="https://github.com/epiis/sportmanager"

# Usuario no-root para seguridad (Cap. III §3.4 - contenedor sin privilegios)
# Instalar curl para el HEALTHCHECK del contenedor
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd -r sportmanager && useradd -r -g sportmanager sportmanager

WORKDIR /app

# Copiar JAR desde el stage de build
COPY --from=builder /build/target/app.jar /app/app.jar

# Configuracion de JVM para contenedor: limits de heap, GC, formato de logs JSON
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 \
    -XX:+UseG1GC \
    -XX:+ExitOnOutOfMemoryError \
    -Djava.security.egd=file:/dev/./urandom \
    -Dfile.encoding=UTF-8"

# Healthcheck via Spring Boot Actuator
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD sh -c 'curl -f http://localhost:${PORT:-8080}/actuator/health || exit 1'

EXPOSE 8080

USER sportmanager

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
