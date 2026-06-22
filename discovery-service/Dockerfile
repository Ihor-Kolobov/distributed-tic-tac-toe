# ── Stage 1: build ────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Gradle wrapper
COPY gradlew .
COPY gradle/ gradle/
RUN chmod +x gradlew

# Root build files
COPY settings.gradle.kts .
COPY build.gradle.kts .

# All submodule build configs (required for multi-module resolution)
COPY discovery-service/build.gradle.kts   discovery-service/
COPY api-gateway/build.gradle.kts         api-gateway/
COPY game-engine-service/build.gradle.kts game-engine-service/
COPY game-session-service/build.gradle.kts game-session-service/

# Resolve dependencies before copying source (improves layer caching)
RUN ./gradlew :discovery-service:dependencies --no-daemon -q

# Module source
COPY discovery-service/src/ discovery-service/src/

RUN ./gradlew :discovery-service:bootJar --no-daemon -x test

# ── Stage 2: runtime ──────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/discovery-service/build/libs/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
