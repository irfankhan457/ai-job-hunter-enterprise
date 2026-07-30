#!/usr/bin/env bash
# Start Postgres + Redis, then run the Spring Boot app (local profile).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

if [[ ! -f "$ROOT/.env" ]]; then
  echo "Copying .env.example -> .env"
  cp "$ROOT/.env.example" "$ROOT/.env"
fi

echo "==> Starting Postgres and Redis"
cd "$ROOT"
docker compose up -d postgres redis

echo "==> Waiting for Postgres..."
for i in $(seq 1 30); do
  if docker compose exec -T postgres pg_isready -U "${POSTGRES_USER:-aijh}" -d "${POSTGRES_DB:-aijobhunter}" >/dev/null 2>&1; then
    break
  fi
  sleep 1
done

echo "==> Starting backend (spring-boot:run -pl app)"
cd "$ROOT/backend"
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-local}"
mvn -pl app spring-boot:run
