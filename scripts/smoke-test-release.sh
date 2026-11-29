#!/usr/bin/env bash
# Simula um usuário recebendo a entrega: baixa a imagem publicada, sobe e testa.
# Requer as variáveis IMAGE (ex.: usuario/reserva-salas) e VERSION (ex.: 1.0.7).
set -euo pipefail

: "${IMAGE:?defina IMAGE, ex.: usuario/reserva-salas}"
: "${VERSION:?defina VERSION, ex.: 1.0.7}"

DIR="$(cd "$(dirname "$0")" && pwd)"
CONTAINER="smoke-test"

finalizar() {
  local codigo=$?
  if [ "$codigo" -ne 0 ]; then
    echo "Smoke test falhou. Logs do container:" >&2
    docker logs "$CONTAINER" 2>&1 || true
  fi
  docker rm -f "$CONTAINER" >/dev/null 2>&1 || true
}
trap finalizar EXIT

echo "Removendo imagens locais para garantir o download do Docker Hub..."
docker rmi "$IMAGE:$VERSION" "$IMAGE:latest" || true
if [ -n "${SEMAPHORE_GIT_SHA:-}" ]; then
  docker rmi "$IMAGE:$SEMAPHORE_GIT_SHA" || true
fi

docker pull "$IMAGE:$VERSION"
docker run -d --name "$CONTAINER" -p 8080:8080 "$IMAGE:$VERSION"

"$DIR/wait-for-health.sh" http://localhost:8080/actuator/health 120
curl -fsS http://localhost:8080/api/salas
echo

echo "Release $VERSION publicada: docker run -p 8080:8080 $IMAGE:$VERSION"
