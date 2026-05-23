#!/usr/bin/env bash

set -Eeuo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

CONTAINER_NAME="oracle-local"
IMAGE_NAME="gvenzl/oracle-xe:21-slim-faststart"
DOCKER_PLATFORM="linux/amd64"

HOST_PORT="1521"
CONTAINER_PORT="1521"

ORACLE_PASSWORD="oracle"
APP_USER="pong"
APP_PASSWORD="pong"
PDB_NAME="XEPDB1"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

info()    { echo -e "${CYAN}[info]${NC}  $*"; }
success() { echo -e "${GREEN}[ok]${NC}    $*"; }
warn()    { echo -e "${YELLOW}[warn]${NC}  $*"; }
error()   { echo -e "${RED}[erro]${NC}  $*" >&2; }

function print_usage() {
  echo "Uso:"
  echo "  ./dev.sh up       Sobe o Oracle local e cria/atualiza o usuário da aplicação"
  echo "  ./dev.sh stop     Para o container sem remover"
  echo "  ./dev.sh down     Remove o container Oracle local"
  echo "  ./dev.sh restart  Remove e sobe novamente o Oracle local"
  echo "  ./dev.sh logs     Mostra logs do Oracle"
  echo "  ./dev.sh status   Mostra status do container Oracle"
  echo "  ./dev.sh sql      Abre SQLPlus com o usuário da aplicação"
  echo "  ./dev.sh sys      Abre SQLPlus como SYSDBA"
}

function container_exists() {
  docker ps -a --format '{{.Names}}' | grep -Eq "^${CONTAINER_NAME}$"
}

function container_running() {
  docker ps --format '{{.Names}}' | grep -Eq "^${CONTAINER_NAME}$"
}

# wait_until <descrição> <tentativas> <intervalo_seg> <função_de_check>
function wait_until() {
  local desc="$1" max="$2" interval="$3"
  shift 3

  info "Aguardando ${desc}..."
  for attempt in $(seq 1 "$max"); do
    if "$@" >/dev/null 2>&1; then
      success "${desc} pronto."
      return 0
    fi
    echo "    tentativa ${attempt}/${max}..."
    sleep "$interval"
  done

  error "${desc} não ficou pronto a tempo."
  echo ""
  echo "Últimos logs:"
  docker logs --tail=100 "${CONTAINER_NAME}"
  exit 1
}

function check_oracle_instance() {
  docker exec -i "${CONTAINER_NAME}" bash -lc "sqlplus -L -S / as sysdba" <<'SQL' | grep -q "OPEN"
SET HEADING OFF;
SET FEEDBACK OFF;
SET PAGESIZE 0;
SELECT status FROM v$instance;
EXIT;
SQL
}

function check_pdb() {
  local result
  result=$(docker exec -i "${CONTAINER_NAME}" bash -lc "sqlplus -L -S / as sysdba" <<SQL || true
SET HEADING OFF;
SET FEEDBACK OFF;
SET PAGESIZE 0;
SET SERVEROUTPUT ON;

DECLARE
    v_open_mode VARCHAR2(30);
BEGIN
    SELECT open_mode
      INTO v_open_mode
      FROM v\$pdbs
     WHERE name = '${PDB_NAME}';

    IF v_open_mode <> 'READ WRITE' THEN
        EXECUTE IMMEDIATE 'ALTER PLUGGABLE DATABASE ${PDB_NAME} OPEN';
    END IF;
END;
/

SELECT open_mode
  FROM v\$pdbs
 WHERE name = '${PDB_NAME}';

EXIT;
SQL
)
  echo "${result}" | grep -q "READ WRITE"
}

function check_listener() {
  nc -z localhost "${HOST_PORT}"
}

function wait_for_oracle() {
  wait_until "instância Oracle"        90 5 check_oracle_instance
  wait_until "PDB ${PDB_NAME}"         90 5 check_pdb
  wait_until "listener :${HOST_PORT}"  90 2 check_listener
}

function ensure_running() {
  if ! container_exists; then
    error "Container ${CONTAINER_NAME} não existe. Execute: ./dev.sh up"
    exit 1
  fi

  if ! container_running; then
    info "Container parado. Iniciando..."
    docker start "${CONTAINER_NAME}"
    wait_for_oracle
  fi
}

function start_container() {
  if container_exists; then
    if container_running; then
      warn "Container ${CONTAINER_NAME} já está rodando."
    else
      info "Iniciando container ${CONTAINER_NAME}..."
      docker start "${CONTAINER_NAME}"
    fi
  else
    info "Criando container ${CONTAINER_NAME}..."
    docker run -d \
      --platform "${DOCKER_PLATFORM}" \
      --name "${CONTAINER_NAME}" \
      -p "${HOST_PORT}:${CONTAINER_PORT}" \
      -e ORACLE_PASSWORD="${ORACLE_PASSWORD}" \
      -e APP_USER="${APP_USER}" \
      -e APP_USER_PASSWORD="${APP_PASSWORD}" \
      "${IMAGE_NAME}"
  fi
}

function create_or_update_app_user() {
  info "Criando/atualizando usuário ${APP_USER} no PDB ${PDB_NAME}..."

  docker exec -i "${CONTAINER_NAME}" bash -lc "sqlplus -L -S / as sysdba" <<SQL
WHENEVER SQLERROR EXIT SQL.SQLCODE;

ALTER SESSION SET CONTAINER = ${PDB_NAME};

DECLARE
    v_count NUMBER;
BEGIN
    SELECT COUNT(1)
      INTO v_count
      FROM dba_users
     WHERE username = UPPER('${APP_USER}');

    IF v_count = 0 THEN
        EXECUTE IMMEDIATE 'CREATE USER ${APP_USER} IDENTIFIED BY ${APP_PASSWORD} DEFAULT TABLESPACE USERS TEMPORARY TABLESPACE TEMP QUOTA UNLIMITED ON USERS';
    ELSE
        EXECUTE IMMEDIATE 'ALTER USER ${APP_USER} IDENTIFIED BY ${APP_PASSWORD} ACCOUNT UNLOCK';
        EXECUTE IMMEDIATE 'ALTER USER ${APP_USER} QUOTA UNLIMITED ON USERS';
    END IF;
END;
/

GRANT CREATE SESSION   TO ${APP_USER};
GRANT CREATE TABLE     TO ${APP_USER};
GRANT CREATE SEQUENCE  TO ${APP_USER};
GRANT CREATE VIEW      TO ${APP_USER};
GRANT CREATE PROCEDURE TO ${APP_USER};
GRANT CREATE TRIGGER   TO ${APP_USER};

EXIT;
SQL

  success "Usuário ${APP_USER} pronto."
}

function resolve_java21() {
  # Verifica se o java corrente já é 21+
  if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
    local v
    v=$("${JAVA_HOME}/bin/java" -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
    [[ "${v}" -ge 21 ]] && echo "${JAVA_HOME}" && return 0
  fi

  # sdkman: versão atual
  local sdk_current="${HOME}/.sdkman/candidates/java/current"
  if [[ -x "${sdk_current}/bin/java" ]]; then
    local v
    v=$("${sdk_current}/bin/java" -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
    [[ "${v}" -ge 21 ]] && echo "${sdk_current}" && return 0
  fi

  # sdkman: qualquer instalação 21.x
  for d in "${HOME}"/.sdkman/candidates/java/21.*/; do
    [[ -x "${d}/bin/java" ]] && echo "${d%/}" && return 0
  done

  return 1
}

function run_migrations() {
  info "Rodando migrations Flyway..."

  local java_home
  if java_home=$(resolve_java21); then
    JAVA_HOME="${java_home}" "${SCRIPT_DIR}/mvnw" \
      -f "${SCRIPT_DIR}/pom.xml" \
      --no-transfer-progress \
      flyway:migrate \
      "-Dflyway.url=jdbc:oracle:thin:@localhost:${HOST_PORT}/${PDB_NAME}" \
      "-Dflyway.user=${APP_USER}" \
      "-Dflyway.password=${APP_PASSWORD}"
  else
    warn "Java 21 não encontrado — migrations não foram aplicadas automaticamente."
    warn "Execute: JAVA_HOME=<caminho-jdk21> ./mvnw flyway:migrate"
    return 0
  fi

  success "Migrations aplicadas."
}

function up() {
  start_container
  wait_for_oracle
  create_or_update_app_user
  run_migrations

  echo ""
  success "Ambiente local pronto."
  echo "  JDBC: jdbc:oracle:thin:@localhost:${HOST_PORT}/${PDB_NAME}"
  echo "  User: ${APP_USER} / ${APP_PASSWORD}"
  echo ""
  echo "  Teste: ./dev.sh sql"
}

function stop() {
  if container_running; then
    info "Parando container ${CONTAINER_NAME}..."
    docker stop "${CONTAINER_NAME}"
    success "Container parado (dados preservados)."
  elif container_exists; then
    warn "Container ${CONTAINER_NAME} já está parado."
  else
    warn "Container ${CONTAINER_NAME} não existe."
  fi
}

function down() {
  if container_exists; then
    info "Removendo container ${CONTAINER_NAME}..."
    docker rm -f "${CONTAINER_NAME}"
    success "Container removido."
  else
    warn "Container ${CONTAINER_NAME} não existe."
  fi
}

function restart() {
  down
  up
}

function logs() {
  if ! container_exists; then
    error "Container ${CONTAINER_NAME} não existe."
    exit 1
  fi
  docker logs -f "${CONTAINER_NAME}"
}

function status() {
  docker ps -a --filter "name=${CONTAINER_NAME}" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
  if container_running; then
    echo ""
    echo "  JDBC: jdbc:oracle:thin:@localhost:${HOST_PORT}/${PDB_NAME}"
    echo "  User: ${APP_USER} / ${APP_PASSWORD}"
  fi
}

function sql() {
  ensure_running
  docker exec -it "${CONTAINER_NAME}" sqlplus "${APP_USER}/${APP_PASSWORD}@localhost:${CONTAINER_PORT}/${PDB_NAME}"
}

function sys() {
  ensure_running
  docker exec -it "${CONTAINER_NAME}" sqlplus / as sysdba
}

case "${1:-}" in
  up)      up      ;;
  stop)    stop    ;;
  down)    down    ;;
  restart) restart ;;
  logs)    logs    ;;
  status)  status  ;;
  sql)     sql     ;;
  sys)     sys     ;;
  *)       print_usage; exit 1 ;;
esac
