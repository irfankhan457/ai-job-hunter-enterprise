#!/usr/bin/env bash
# Run backend tests (unit + integration).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT/backend"
mvn -B test
echo "==> Backend tests passed"
