#!/usr/bin/env bash
#
# Smoke test for distributed-tic-tac-toe via API Gateway.
#
# Start order:
#   1. ./gradlew :discovery-service:bootRun
#   2. ./gradlew :game-engine-service:bootRun
#   3. ./gradlew :game-session-service:bootRun
#   4. ./gradlew :api-gateway:bootRun
#   5. ./scripts/smoke-test.sh

set -euo pipefail

GATEWAY="http://localhost:8080"

# ── helpers ────────────────────────────────────────────────────────────────

print_step() {
  echo ""
  echo "──────────────────────────────────────────"
  echo "  $1"
  echo "──────────────────────────────────────────"
}

print_response() {
  if command -v jq &>/dev/null; then
    echo "$1" | jq .
  else
    echo "$1"
  fi
}

extract_session_id() {
  local json="$1"
  if command -v jq &>/dev/null; then
    echo "$json" | jq -r '.sessionId'
  else
    # fallback: extract value after "sessionId":"
    echo "$json" | grep -o '"sessionId":"[^"]*"' | sed 's/"sessionId":"//;s/"//'
  fi
}

# ── step 1: create session ─────────────────────────────────────────────────

print_step "Step 1 — Create session (POST /sessions)"

CREATE_RESPONSE=$(curl -s -X POST "$GATEWAY/sessions" \
  -H "Content-Type: application/json")

echo "Response:"
print_response "$CREATE_RESPONSE"

SESSION_ID=$(extract_session_id "$CREATE_RESPONSE")

if [ -z "$SESSION_ID" ] || [ "$SESSION_ID" = "null" ]; then
  echo "ERROR: could not extract sessionId from response"
  exit 1
fi

echo ""
echo "Session ID: $SESSION_ID"

# ── step 2: run simulation ─────────────────────────────────────────────────

print_step "Step 2 — Run simulation (POST /sessions/$SESSION_ID/simulate)"

SIMULATE_RESPONSE=$(curl -s -X POST "$GATEWAY/sessions/$SESSION_ID/simulate" \
  -H "Content-Type: application/json")

echo "Response:"
print_response "$SIMULATE_RESPONSE"

# ── step 3: get final session state ───────────────────────────────────────

print_step "Step 3 — Get final session state (GET /sessions/$SESSION_ID)"

GET_RESPONSE=$(curl -s "$GATEWAY/sessions/$SESSION_ID")

echo "Response:"
print_response "$GET_RESPONSE"

# ── summary ────────────────────────────────────────────────────────────────

print_step "Summary"

if command -v jq &>/dev/null; then
  STATUS=$(echo "$GET_RESPONSE"     | jq -r '.status')
  GAME_STATUS=$(echo "$GET_RESPONSE" | jq -r '.gameStatus')
  WINNER=$(echo "$GET_RESPONSE"     | jq -r '.winner')
  MOVES=$(echo "$GET_RESPONSE"      | jq '.moveHistory | length')
else
  STATUS=$(echo "$GET_RESPONSE"     | grep -o '"status":"[^"]*"'     | head -1 | sed 's/"status":"//;s/"//')
  GAME_STATUS=$(echo "$GET_RESPONSE" | grep -o '"gameStatus":"[^"]*"' | sed 's/"gameStatus":"//;s/"//')
  WINNER=$(echo "$GET_RESPONSE"     | grep -o '"winner":"[^"]*"'     | sed 's/"winner":"//;s/"//')
  MOVES="(install jq for move count)"
fi

echo "  Session status : $STATUS"
echo "  Game status    : $GAME_STATUS"
echo "  Winner         : $WINNER"
echo "  Moves played   : $MOVES"
echo ""
echo "Smoke test complete."
