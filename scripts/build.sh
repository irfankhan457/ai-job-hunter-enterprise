#!/usr/bin/env bash
# Build backend (Maven) and Angular frontend.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

echo "==> Backend: mvn package"
cd "$ROOT/backend"
mvn -B -DskipTests package

echo "==> Frontend: npm ci && npm run build"
cd "$ROOT/frontend-ng"
if [[ -f package-lock.json ]]; then
  npm ci
else
  npm install
fi
npm run build

echo "==> Build complete"
echo "    Backend JAR: backend/app/target/app-*.jar"
echo "    Frontend:    frontend-ng/dist/"
