#!/usr/bin/env bash
set -euo pipefail

# Remote Docker deployment script for Pre-Production and Production servers.
# Usage:
#   TARGET_HOST=192.168.1.20 TARGET_USER=ubuntu SSH_KEY=/path/to/key \
#   ENV_NAME=preprod IMAGE_NAME=covoiturage-app IMAGE_TAG=42 APP_PORT=8081 \
#   DB_NAME=covoiturage DB_USER=covoiturage_user DB_PASSWORD=secret \
#   ./deploy/deploy-remote.sh

: "${TARGET_HOST:?TARGET_HOST is required}"
: "${TARGET_USER:=ubuntu}"
: "${SSH_KEY:?SSH_KEY is required}"
: "${ENV_NAME:?ENV_NAME is required}"
: "${IMAGE_NAME:=covoiturage-app}"
: "${IMAGE_TAG:?IMAGE_TAG is required}"
: "${APP_PORT:=8081}"
: "${DB_NAME:=covoiturage}"
: "${DB_USER:=covoiturage_user}"
: "${DB_PASSWORD:=covoiturage}"
: "${DEPLOY_DIR:=/opt/covoiturage-${ENV_NAME}}"
: "${HEALTH_TIMEOUT_SECONDS:=120}"

SSH_OPTS=(-i "${SSH_KEY}" -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -o BatchMode=yes)
REMOTE="${TARGET_USER}@${TARGET_HOST}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "==> [${ENV_NAME}] Preparing remote directory ${DEPLOY_DIR} on ${REMOTE}"
ssh "${SSH_OPTS[@]}" "${REMOTE}" "mkdir -p '${DEPLOY_DIR}/db'"

echo "==> [${ENV_NAME}] Transferring Docker image ${IMAGE_NAME}:${IMAGE_TAG} to ${REMOTE}"
docker save "${IMAGE_NAME}:${IMAGE_TAG}" | gzip | ssh "${SSH_OPTS[@]}" "${REMOTE}" "gunzip | docker load"

echo "==> [${ENV_NAME}] Uploading compose.yaml and database schema"
scp "${SSH_OPTS[@]}" "${SCRIPT_DIR}/compose.yaml" "${REMOTE}:${DEPLOY_DIR}/compose.yaml"
scp "${SSH_OPTS[@]}" "${SCRIPT_DIR}/db/init.sql" "${REMOTE}:${DEPLOY_DIR}/db/init.sql"

echo "==> [${ENV_NAME}] Writing environment configuration and starting containers"
ssh "${SSH_OPTS[@]}" "${REMOTE}" "cat > '${DEPLOY_DIR}/.env' <<'EOF'
ENV_NAME=${ENV_NAME}
IMAGE_NAME=${IMAGE_NAME}
IMAGE_TAG=${IMAGE_TAG}
APP_PORT=${APP_PORT}
DB_NAME=${DB_NAME}
DB_USER=${DB_USER}
DB_PASSWORD=${DB_PASSWORD}
EOF
chmod 600 '${DEPLOY_DIR}/.env'
cd '${DEPLOY_DIR}'
docker compose up -d db
docker compose up -d --force-recreate --no-deps app
"

echo "==> [${ENV_NAME}] Waiting for http://${TARGET_HOST}:${APP_PORT}/application/login (timeout: ${HEALTH_TIMEOUT_SECONDS}s)"
ELAPSED=0
while [ "${ELAPSED}" -lt "${HEALTH_TIMEOUT_SECONDS}" ]; do
    if curl -fsS "http://${TARGET_HOST}:${APP_PORT}/application/login" >/dev/null 2>&1; then
        echo "==> [${ENV_NAME}] Application is UP and healthy (${ELAPSED}s)"
        exit 0
    fi
    sleep 3
    ELAPSED=$((ELAPSED + 3))
done

echo "ERROR: [${ENV_NAME}] Application failed health check after ${HEALTH_TIMEOUT_SECONDS}s"
ssh "${SSH_OPTS[@]}" "${REMOTE}" "cd '${DEPLOY_DIR}' && docker compose logs --tail=80 app" || true
exit 1
