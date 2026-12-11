#!/bin/zsh
set -eu
cd "${0:A:h}/.."

if [[ -z "${JAVA_HOME:-}" && -x /usr/libexec/java_home ]]; then
    export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
fi
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
if ! command -v "$JAVA_BIN" >/dev/null 2>&1; then
    echo 'Установите JDK 21 и задайте JAVA_HOME или добавьте java в PATH.' >&2
    exit 1
fi

if ! command -v mvn >/dev/null 2>&1; then
    echo 'Установите Maven и добавьте mvn в PATH.' >&2
    exit 1
fi
exec mvn -B package
