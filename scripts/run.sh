#!/bin/zsh
set -eu
cd "${0:A:h}/.."

if [[ ! -f .env ]]; then
    echo 'Создайте .env по .env.example' >&2
    exit 1
fi
set -a
source .env
set +a

if [[ -z "${JAVA_HOME:-}" && -x /usr/libexec/java_home ]]; then
    export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
fi
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
if ! command -v "$JAVA_BIN" >/dev/null 2>&1; then
    echo 'Установите JDK 21 и задайте JAVA_HOME или добавьте java в PATH.' >&2
    exit 1
fi

exec "$JAVA_BIN" -Duser.timezone=Europe/Moscow -jar target/dental-clinic-1.0.0.jar
