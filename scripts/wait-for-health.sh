#!/usr/bin/env bash
# Espera uma URL responder com sucesso.
# Uso: wait-for-health.sh <url> <timeout_segundos>
set -euo pipefail

if [ "$#" -ne 2 ]; then
  echo "Uso: $0 <url> <timeout_segundos>" >&2
  exit 2
fi

URL="$1"
TIMEOUT="$2"
LIMITE=$((SECONDS + TIMEOUT))

echo "Aguardando $URL (até ${TIMEOUT}s)..."
until curl -fsS --max-time 5 -o /dev/null "$URL" 2>/dev/null; do
  if [ "$SECONDS" -ge "$LIMITE" ]; then
    echo "ERRO: $URL não respondeu em ${TIMEOUT}s" >&2
    exit 1
  fi
  sleep 3
done
echo "OK: $URL está no ar"
