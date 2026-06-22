# Distributed Tic Tac Toe

A microservices-based Tic Tac Toe simulation built as a backend engineering assignment.
The system automatically plays complete games, coordinating between independent services through an API Gateway and a service registry.

---

## Overview

There are no human players. When a simulation is triggered, the **game-session-service** drives the match: it picks moves deterministically and sends each one to the **game-engine-service**, which validates the move, updates the board, and detects wins or draws. The final game state — board, move history, winner — is returned to the caller through the **api-gateway**.

A minimal browser UI ships with the project to make it easy to trigger a simulation and inspect the result.

---

## Architecture

```
Browser UI
    │
    ▼
API Gateway  (port 8080)
    │
    ├──▶  Game Session Service  (port 8082)
    │           │
    │           └──▶  Game Engine Service  (port 8081)
    │
    └──▶  Game Engine Service  (port 8081)  ← direct game calls also routed here

All services register with:
    Eureka Discovery Server  (port 8761)
```

| Service | Role |
|---|---|
| `discovery-service` | Eureka Server — service registry |
| `api-gateway` | Spring Cloud Gateway — single entry point, load-balanced routing |
| `game-engine-service` | Game rules: board state, move validation, win/draw detection |
| `game-session-service` | Session lifecycle: creates games, drives automated moves, records history |
| `ui` | Static HTML/CSS/JS UI — no build step, not containerized |

---

## Tech Stack

| Concern | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.4 |
| Gateway | Spring Cloud Gateway (reactive) |
| Service discovery | Spring Cloud Netflix Eureka |
| HTTP client | WebClient (reactive, load-balanced) |
| Build | Gradle 9 with Kotlin DSL |
| Testing | JUnit 5 + Mockito + AssertJ |
| Containers | Docker + Docker Compose |
| Frontend | Vanilla HTML / CSS / JavaScript |

---

## API Endpoints via Gateway

All calls go to `http://localhost:8080`.

### Sessions (game-session-service)

| Method | Path | Description |
|---|---|---|
| `POST` | `/sessions` | Create a new game session |
| `POST` | `/sessions/{sessionId}/simulate` | Run full automated simulation |
| `GET` | `/sessions/{sessionId}` | Get current session state |

### Games (game-engine-service)

| Method | Path | Description |
|---|---|---|
| `POST` | `/games/{gameId}` | Create a new game |
| `POST` | `/games/{gameId}/move` | Apply a single move |
| `GET` | `/games/{gameId}` | Get current board state |

---

## Run with Docker Compose

```bash
# Build images and start all services
docker compose up --build

# Stop and remove containers
docker compose down
```

Startup order is enforced by healthchecks: Eureka → Engine → Session → Gateway.

---

## Smoke Test

With the backend running:

```bash
./scripts/smoke-test.sh
```

The script creates a session, triggers simulation, and prints the final board, winner, and move history. Uses `jq` for pretty output if available.

---

## Run Tests

```bash
./gradlew test
```

**19 unit tests** pass across two modules:

- `game-engine-service` — 11 tests covering game creation, move validation, win/draw detection, and concurrent safety
- `game-session-service` — 8 tests covering session lifecycle, full simulation flow, error handling, and history preservation

---

## Open the UI

The UI is a plain HTML/CSS/JavaScript application. It is intentionally not containerized — serve it locally while the backend is running:

```bash
python3 -m http.server 3000 --directory ui
```

Then open `http://localhost:3000` in a browser.

The gateway allows CORS from `http://localhost:3000`, `http://127.0.0.1:3000`, and `null` (file:// origin).

---

## Design Notes

- **In-memory storage** — `ConcurrentHashMap` in both services; no database required by the assignment.
- **Thread safety** — the engine uses `synchronized(game)` per game instance; the session service uses `synchronized(session)` per session. Concurrent moves on different games/sessions don't block each other.
- **Deterministic move strategy** — center → corners → edges. Both players follow the same priority, which produces a DRAW on a fresh board after all 9 cells are filled.
- **Eureka + Gateway** — included as a production-like enhancement to demonstrate service discovery and load-balanced routing, even though a single instance per service is used locally.

---

## Possible Improvements

- **Persistent storage** — replace `ConcurrentHashMap` with PostgreSQL + Spring Data JPA
- **Integration tests** — use Testcontainers to spin up real service instances and verify end-to-end flows
- **Smarter move strategy** — minimax or alpha-beta pruning to play optimally or allow configurable difficulty
