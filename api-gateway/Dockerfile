# ── Stage 1: build ────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

COPY gradlew .
COPY gradle/ gradle/
RUN chmod +x gradlew

COPY settings.gradle.kts .
COPY build.gradle.kts .

COPY discovery-service/build.gradle.kts   discovery-service/
COPY api-gateway/build.gradle.kts         api-gateway/
COPY game-engine-service/build.gradle.kts game-engine-service/
COPY game-session-service/build.gradle.kts game-session-service/

RUN ./gradlew :api-gateway:dependencies --no-daemon -q

COPY api-gateway/src/ api-gateway/src/

RUN ./gradlew :api-gateway:bootJar --no-daemon -x test

# ── Stage 2: runtime ──────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/api-gateway/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
