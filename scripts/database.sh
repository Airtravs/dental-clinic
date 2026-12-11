#!/bin/zsh
set -eu
cd "${0:A:h}/.."
PG_BIN="${PG_BIN:-$PWD/../work/tools/pgsql/bin}"
if [[ ! -x "$PG_BIN/pg_ctl" ]]; then echo 'Задайте PG_BIN: каталог bin установленного PostgreSQL 17.'; exit 1; fi
mkdir -p .local
chmod 700 .local
if [[ ! -f .env ]]; then echo 'Создайте .env по .env.example и задайте собственные локальные пароли.'; exit 1; fi
set -a
source .env
set +a
export PGPASSWORD="$DB_PASSWORD"
case "${1:-start}" in
start)
 if [[ ! -f .local/postgres/PG_VERSION ]]; then
  umask 077
  print -r -- "$DB_PASSWORD" > .local/init-password
  trap 'rm -f .local/init-password' EXIT
  "$PG_BIN/initdb" -D "$PWD/.local/postgres" -U "$DB_USER" --pwfile="$PWD/.local/init-password" --auth=scram-sha-256 --encoding=UTF8 --locale=C
  cat >> .local/postgres/postgresql.conf <<'CONF'
listen_addresses = '127.0.0.1'
port = 5433
unix_socket_directories = ''
timezone = 'Europe/Moscow'
CONF
 fi
 if ! "$PG_BIN/pg_ctl" -D "$PWD/.local/postgres" status >/dev/null 2>&1; then
  "$PG_BIN/pg_ctl" -D "$PWD/.local/postgres" -l "$PWD/.local/postgres.log" start
 fi
 if [[ $("$PG_BIN/psql" -h 127.0.0.1 -p 5433 -U "$DB_USER" -d postgres -Atc "SELECT count(*) FROM pg_database WHERE datname='dental_clinic'") == 0 ]]; then
  "$PG_BIN/createdb" -h 127.0.0.1 -p 5433 -U "$DB_USER" dental_clinic
 fi
 echo 'PostgreSQL: 127.0.0.1:5433, база dental_clinic'
 ;;
stop) "$PG_BIN/pg_ctl" -D "$PWD/.local/postgres" stop -m fast ;;
*) echo 'Использование: ./scripts/database.sh start|stop'; exit 1 ;;
esac
