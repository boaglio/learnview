#!/usr/bin/env bash
#
# Starts LearnView (MongoDB + API + web app) with Docker and opens it in the
# browser as soon as it answers. Docker Compose runs in this terminal, showing
# the logs: press Ctrl+C to stop everything (questions and tests are kept).
#
set -euo pipefail
cd "$(dirname "$0")"

APP_URL="http://localhost:8080"
HEALTH_URL="http://localhost:9000/actuator/health"

fail() { echo "ERROR: $*" >&2; exit 1; }

command -v docker >/dev/null 2>&1 || fail "Docker is not installed: https://docs.docker.com/get-docker/"
docker info >/dev/null 2>&1 || fail "Docker is not running. Start it and try again."
docker compose version >/dev/null 2>&1 || fail "Docker Compose v2 is missing (the 'docker compose' command)."

# true when the URL answers with a 2xx status
answers() {
    if command -v curl >/dev/null 2>&1; then
        curl -fsS -o /dev/null --max-time 3 "$1" 2>/dev/null
    else
        wget -q -O /dev/null --timeout=3 "$1" 2>/dev/null
    fi
}

open_browser() {
    if [[ -n "${WSL_DISTRO_NAME:-}" ]] && command -v cmd.exe >/dev/null 2>&1; then
        cmd.exe /c start "" "$APP_URL" >/dev/null 2>&1 || true
    elif command -v xdg-open >/dev/null 2>&1; then
        xdg-open "$APP_URL" >/dev/null 2>&1 || true
    elif command -v open >/dev/null 2>&1; then
        open "$APP_URL" || true
    fi
}

# in the background: wait until the API and the web app answer, then open the browser
open_when_ready() {
    until answers "$HEALTH_URL" && answers "$APP_URL"; do
        sleep 2
    done
    echo
    echo ">>> LearnView is running at $APP_URL (press Ctrl+C to stop it)"
    echo
    open_browser
}

open_when_ready &
waiter=$!
trap 'kill "$waiter" 2>/dev/null || true' EXIT

echo "Starting LearnView (the first run builds the images and takes a few minutes)..."
docker compose up --build
