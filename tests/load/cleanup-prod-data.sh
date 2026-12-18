#!/usr/bin/env bash
set -euo pipefail

: "${TARGET_HOST:?TARGET_HOST is required}"
: "${TARGET_USER:=ubuntu}"
: "${SSH_KEY:?SSH_KEY is required}"
: "${DEPLOY_DIR:?DEPLOY_DIR is required}"

SSH_OPTS=(-i "${SSH_KEY}" -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -o BatchMode=yes)

echo "==> Deleting the open and cancelled ride requests of the load-test accounts on ${TARGET_HOST}"
ssh "${SSH_OPTS[@]}" "${TARGET_USER}@${TARGET_HOST}" \
    "cd '${DEPLOY_DIR}' && docker compose exec -T db sh -c 'psql -v ON_ERROR_STOP=1 -U \"\$POSTGRES_USER\" -d \"\$POSTGRES_DB\"'" <<'SQL'
DELETE FROM ride_request r
USING user_account u
WHERE r.passenger_id = u.id
  AND u.email LIKE 'load.passenger.%@example.com'
  AND r.status IN ('PENDING', 'CANCELLED');
SQL
