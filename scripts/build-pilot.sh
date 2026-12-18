#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
(
  cd frontend
  npm ci
  npm run build
)
(
  cd backend
  mvn -B -ntp -Ppilot-bundle clean package
  jar tf target/educational-intelligence-0.1.0-SNAPSHOT.jar | grep -F 'BOOT-INF/classes/static/index.html'
)
printf '\nPacote pronto: backend/target/educational-intelligence-0.1.0-SNAPSHOT.jar\n'
