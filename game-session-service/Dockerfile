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

RUN ./gradlew :game-session-service:dependencies --no-daemon -q

COPY game-session-service/src/ game-session-service/src/

RUN ./gradlew :game-session-service:bootJar --no-daemon -x test

# ── Stage 2: runtime ──────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/game-session-service/build/libs/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
