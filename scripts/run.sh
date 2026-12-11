#!/bin/zsh
set -eu
cd "${0:A:h}/.."
if [[ ! -f .env ]]; then echo 'Создайте .env по .env.example'; exit 1; fi
set -a
source .env
set +a
if [[ -z "${JAVA_HOME:-}" ]]; then
 if [[ -d ../work/tools/jdk-21.0.13.1+2/Contents/Home ]]; then export JAVA_HOME="$PWD/../work/tools/jdk-21.0.13.1+2/Contents/Home"; else export JAVA_HOME="$(/usr/libexec/java_home -v 21)"; fi
fi
exec "$JAVA_HOME/bin/java" -Duser.timezone=Europe/Moscow -jar target/dental-clinic-1.0.0.jar
