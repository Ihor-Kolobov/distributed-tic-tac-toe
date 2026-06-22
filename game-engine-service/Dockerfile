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

RUN ./gradlew :game-engine-service:dependencies --no-daemon -q

COPY game-engine-service/src/ game-engine-service/src/

RUN ./gradlew :game-engine-service:bootJar --no-daemon -x test

# ── Stage 2: runtime ──────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/game-engine-service/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
