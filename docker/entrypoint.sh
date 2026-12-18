#!/bin/sh
set -eu

DB_HOST="${DB_HOST:-db}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-covoiturage}"
DB_USER="${DB_USER:-covoiturage_user}"
: "${DB_PASSWORD:?DB_PASSWORD must be set}"
DB_URL="${DB_URL:-jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}}"

TOMEE_CONF=/usr/local/tomee/conf

escape_property() {
    printf '%s' "$1" | sed 's/\\/\\\\/g'
}

umask 077
{
    cat "${TOMEE_CONF}/system.properties.base"
    printf '\n'
    printf 'covoiturage.db.url=%s\n' "$(escape_property "${DB_URL}")"
    printf 'covoiturage.db.user=%s\n' "$(escape_property "${DB_USER}")"
    printf 'covoiturage.db.password=%s\n' "$(escape_property "${DB_PASSWORD}")"
} > "${TOMEE_CONF}/system.properties"

unset DB_PASSWORD

exec catalina.sh run
