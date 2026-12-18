#!/usr/bin/env bash
set -euo pipefail

: "${TARGET_HOST:?TARGET_HOST is required}"
: "${TARGET_USER:=ubuntu}"
: "${SSH_KEY:?SSH_KEY is required}"
: "${ENV_NAME:?ENV_NAME is required}"
: "${IMAGE_NAME:=covoiturage-app}"
: "${IMAGE_TAG:?IMAGE_TAG is required}"
: "${APP_PORT:=8081}"
: "${DB_NAME:=covoiturage}"
: "${DB_USER:=covoiturage_user}"
: "${DB_PASSWORD:?DB_PASSWORD is required}"
: "${DEPLOY_DIR:=/opt/covoiturage-${ENV_NAME}}"
: "${HEALTH_TIMEOUT_SECONDS:=120}"

SSH_OPTS=(-i "${SSH_KEY}" -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -o BatchMode=yes)
REMOTE="${TARGET_USER}@${TARGET_HOST}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
HEALTH_URL="http://${TARGET_HOST}:${APP_PORT}/application/health"

remote() {
    ssh "${SSH_OPTS[@]}" "${REMOTE}" "$@"
}

wait_for_health() {
    local elapsed=0
    echo "==> [${ENV_NAME}] Waiting for ${HEALTH_URL} (timeout: ${HEALTH_TIMEOUT_SECONDS}s)"
    while [ "${elapsed}" -lt "${HEALTH_TIMEOUT_SECONDS}" ]; do
        if curl -fsS --max-time 5 "${HEALTH_URL}" >/dev/null 2>&1; then
            echo "==> [${ENV_NAME}] Application and database are UP (${elapsed}s)"
            return 0
        fi
        sleep 3
        elapsed=$((elapsed + 3))
    done
    return 1
}

echo "==> [${ENV_NAME}] Preparing remote directory ${DEPLOY_DIR} on ${REMOTE}"
remote "mkdir -p '${DEPLOY_DIR}/db'"

echo "==> [${ENV_NAME}] Transferring Docker image ${IMAGE_NAME}:${IMAGE_TAG} to ${REMOTE}"
docker save "${IMAGE_NAME}:${IMAGE_TAG}" | gzip | remote "gunzip | docker load"

echo "==> [${ENV_NAME}] Uploading compose.yaml and database schema"
scp "${SSH_OPTS[@]}" "${SCRIPT_DIR}/compose.yaml" "${REMOTE}:${DEPLOY_DIR}/compose.yaml"
scp "${SSH_OPTS[@]}" "${SCRIPT_DIR}/db/init.sql" "${REMOTE}:${DEPLOY_DIR}/db/init.sql"

echo "==> [${ENV_NAME}] Backing up previous .env and writing new configuration"
remote "cd '${DEPLOY_DIR}' && if [ -f .env ]; then cp -p .env .env.previous; fi"
printf "%s='%s'\n" \
    ENV_NAME "${ENV_NAME}" \
    IMAGE_NAME "${IMAGE_NAME}" \
    IMAGE_TAG "${IMAGE_TAG}" \
    APP_PORT "${APP_PORT}" \
    DB_NAME "${DB_NAME}" \
    DB_USER "${DB_USER}" \
    DB_PASSWORD "${DB_PASSWORD}" \
    | remote "umask 077 && cat > '${DEPLOY_DIR}/.env'"

echo "==> [${ENV_NAME}] Starting database and application containers"
if remote "cd '${DEPLOY_DIR}' && docker compose up -d --wait db && docker compose up -d --force-recreate --no-deps app" \
    && wait_for_health; then
    remote "rm -f '${DEPLOY_DIR}/.env.previous'" || true
    exit 0
fi

echo "ERROR: [${ENV_NAME}] Version ${IMAGE_TAG} failed health check. Last application logs:" >&2
remote "cd '${DEPLOY_DIR}' && docker compose logs --tail=80 app" >&2 || true

if remote "test -f '${DEPLOY_DIR}/.env.previous'"; then
    echo "==> [${ENV_NAME}] Rolling back to previous .env configuration" >&2
    if remote "cd '${DEPLOY_DIR}' && mv .env.previous .env && docker compose up -d --force-recreate --no-deps app" \
        && wait_for_health; then
        echo "==> [${ENV_NAME}] Rollback succeeded" >&2
    else
        echo "ERROR: [${ENV_NAME}] Rollback failed" >&2
    fi
fi

exit 1
