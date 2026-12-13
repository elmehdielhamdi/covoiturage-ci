#!/bin/sh
set -eu

DB_HOST="${DB_HOST:-db}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-covoiturage}"
DB_USER="${DB_USER:-covoiturage_user}"
DB_PASSWORD="${DB_PASSWORD:-covoiturage}"
DB_URL="${DB_URL:-jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}}"

export CATALINA_OPTS="${CATALINA_OPTS:-} -Dcovoiturage.db.url=${DB_URL} -Dcovoiturage.db.user=${DB_USER} -Dcovoiturage.db.password=${DB_PASSWORD}"

exec catalina.sh run
