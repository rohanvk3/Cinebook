#!/usr/bin/env bash
# Build a release on Linux, using the same CPU architecture as the server.
set -euo pipefail
cd "$(dirname "$0")/../.."
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
mkdir -p "$stage"/{api,web}
(
  cd backend
  bash ./mvnw --batch-mode clean package
  cp target/cinebook-*.jar "$stage/api/cinebook.jar"
)
(
  cd frontend
  npm ci
  CINEBOOK_STANDALONE=1 NEXT_PUBLIC_SAME_ORIGIN=1 npm run build
  cp -a .next/standalone/. "$stage/web/"
  cp -a .next/static "$stage/web/.next/"
  cp -a public "$stage/web/"
)
test -f "$stage/web/server.js"
mkdir -p release
tar -C "$stage" -czf release/cinebook-linux.tar.gz api web
printf 'Release saved to %s/release/cinebook-linux.tar.gz\n' "$PWD"
