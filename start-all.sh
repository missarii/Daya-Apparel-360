#!/usr/bin/env bash
# =============================================================================
# Daya Apparel 360 - All-in-One Startup Script
# Starts: Backend (Spring Boot + embedded H2 database) and Frontend (Vite)
# Usage: ./start-all.sh        (start everything)
#        ./start-all.sh stop   (stop everything)
# =============================================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOGS_DIR="$ROOT_DIR/logs"

# ---------------------------------------------------------------------------
# Stop action
# ---------------------------------------------------------------------------
if [ "${1:-}" = "stop" ]; then
  echo "Stopping Daya Apparel 360 services…"
  if [ -f "$LOGS_DIR/backend.pid" ]; then
    kill "$(cat "$LOGS_DIR/backend.pid")" 2>/dev/null || true
    rm -f "$LOGS_DIR/backend.pid"
    echo "Backend stopped."
  fi
  if [ -f "$LOGS_DIR/frontend.pid" ]; then
    kill "$(cat "$LOGS_DIR/frontend.pid")" 2>/dev/null || true
    rm -f "$LOGS_DIR/frontend.pid"
    echo "Frontend stopped."
  fi
  pkill -f "vite" 2>/dev/null || true
  pkill -f "daya-apparel-erp" 2>/dev/null || true
  echo "All services stopped."
  exit 0
fi

BACKEND_DIR="$ROOT_DIR/backend"
FRONTEND_DIR="$ROOT_DIR/frontend"
BACKEND_JAR="$BACKEND_DIR/target/daya-apparel-erp-1.0.0.jar"

mkdir -p "$LOGS_DIR"

log() { echo "[$(date '+%H:%M:%S')] $*"; }
BACKEND_DIR="$ROOT_DIR/backend"
FRONTEND_DIR="$ROOT_DIR/frontend"
LOGS_DIR="$ROOT_DIR/logs"
BACKEND_JAR="$BACKEND_DIR/target/daya-apparel-erp-1.0.0.jar"

mkdir -p "$LOGS_DIR"

log() { echo "[$(date '+%H:%M:%S')] $*"; }

# ---------------------------------------------------------------------------
# 1. Backend (includes embedded H2 database)
# ---------------------------------------------------------------------------
if [ ! -f "$BACKEND_JAR" ]; then
  log "Backend JAR not found at $BACKEND_JAR — building backend first…"
  (cd "$BACKEND_DIR" && ./mvnw -q -DskipTests package 2>/dev/null || mvn -q -DskipTests package)
fi

log "Starting Daya Apparel 360 Backend (port 8080)…"
cd "$BACKEND_DIR"
nohup java -jar "$BACKEND_JAR" > "$LOGS_DIR/backend.log" 2>&1 &
BACKEND_PID=$!
echo "$BACKEND_PID" > "$LOGS_DIR/backend.pid"
log "Backend PID: $BACKEND_PID"

# Wait for backend to be ready
log "Waiting for backend to be ready on port 8080…"
for i in $(seq 1 60); do
  if curl -sf "http://localhost:8080/actuator/health" >/dev/null 2>&1; then
    log "Backend is UP ✅"
    break
  fi
  if [ "$i" -eq 60 ]; then
    log "Backend did not become ready in time. Check $LOGS_DIR/backend.log"
  fi
  sleep 2
done

# ---------------------------------------------------------------------------
# 2. Frontend (Vite dev server)
# ---------------------------------------------------------------------------
log "Starting Frontend (port 5173)…"
cd "$FRONTEND_DIR"
nohup npm run dev > "$LOGS_DIR/frontend.log" 2>&1 &
FRONTEND_PID=$!
echo "$FRONTEND_PID" > "$LOGS_DIR/frontend.pid"
log "Frontend PID: $FRONTEND_PID"

echo ""
log "============================================================"
log " Daya Apparel 360 is starting up!"
log " Backend  : http://localhost:8080  (PID $BACKEND_PID)"
log " Frontend : http://localhost:5173  (PID $FRONTEND_PID)"
log " Logs     : $LOGS_DIR/"
log "============================================================"
echo ""
log "Tip: Run './start-all.sh stop' to stop all services."
# devops update on 2022-10-13
# devops update on 2022-10-20
# devops update on 2022-11-02
# devops update on 2022-11-03
# devops update on 2022-11-11
# devops update on 2022-11-14
# devops update on 2022-11-14
# devops update on 2022-11-15
# devops update on 2022-12-07
# devops update on 2022-12-17
# devops update on 2022-12-29
# devops update on 2023-02-22
# devops update on 2023-04-15
# devops update on 2023-05-25
# devops update on 2023-07-14
# devops update on 2022-11-04
# devops update on 2022-11-10
# devops update on 2022-11-15
# devops update on 2022-12-10
# devops update on 2023-02-13
# devops update on 2023-03-10
# devops update on 2023-07-03
# devops update on 2023-08-14
# devops update on 2023-12-30
# devops update on 2024-01-26
