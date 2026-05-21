#!/usr/bin/env bash

set -Eeuo pipefail

CONTAINER_NAME="oracle-local"
IMAGE_NAME="gvenzl/oracle-xe:21-slim-faststart"
DOCKER_PLATFORM="linux/amd64"

HOST_PORT="1521"
CONTAINER_PORT="1521"

ORACLE_PASSWORD="oracle"
APP_USER="pong"
APP_PASSWORD="pong"
PDB_NAME="XEPDB1"

function print_usage() {
  echo "Uso:"
  echo "  ./dev.sh up       Sobe o Oracle local e cria/atualiza o usuário da aplicação"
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

function start_container() {
  if container_exists; then
    echo "Container ${CONTAINER_NAME} já existe."

    if container_running; then
      echo "Container ${CONTAINER_NAME} já está rodando."
    else
      echo "Iniciando container ${CONTAINER_NAME}..."
      docker start "${CONTAINER_NAME}"
    fi
  else
    echo "Criando container ${CONTAINER_NAME}..."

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

function wait_for_oracle_instance() {
  echo "Aguardando instância Oracle responder..."

  for attempt in {1..90}; do
    result=$(docker exec -i "${CONTAINER_NAME}" bash -lc "sqlplus -L -S / as sysdba" <<'SQL' || true
SET HEADING OFF;
SET FEEDBACK OFF;
SET PAGESIZE 0;
SELECT status FROM v$instance;
EXIT;
SQL
)

    if echo "${result}" | grep -q "OPEN"; then
      echo "Instância Oracle está aberta."
      return 0
    fi

    echo "Tentativa ${attempt}/90: instância Oracle ainda não está pronta..."
    sleep 5
  done

  echo "Oracle não ficou pronto dentro do tempo esperado."
  echo ""
  echo "Últimos logs:"
  docker logs --tail=100 "${CONTAINER_NAME}"
  exit 1
}

function wait_for_pdb() {
  echo "Aguardando PDB ${PDB_NAME} ficar em READ WRITE..."

  for attempt in {1..90}; do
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

    if echo "${result}" | grep -q "READ WRITE"; then
      echo "PDB ${PDB_NAME} está em READ WRITE."
      return 0
    fi

    echo "Tentativa ${attempt}/90: PDB ${PDB_NAME} ainda não está pronto..."
    sleep 5
  done

  echo "PDB ${PDB_NAME} não ficou pronto dentro do tempo esperado."
  echo ""
  echo "Últimos logs:"
  docker logs --tail=100 "${CONTAINER_NAME}"
  exit 1
}

function wait_for_host_listener() {
  echo "Aguardando listener Oracle responder no host localhost:${HOST_PORT}..."

  for attempt in {1..90}; do
    if nc -z localhost "${HOST_PORT}" >/dev/null 2>&1; then
      echo "Listener Oracle está acessível pelo host."
      return 0
    fi

    echo "Tentativa ${attempt}/90: listener ainda não acessível no host..."
    sleep 2
  done

  echo "Listener Oracle não ficou acessível no host dentro do tempo esperado."
  echo ""
  echo "Status do container:"
  docker ps -a --filter "name=${CONTAINER_NAME}"

  echo ""
  echo "Portas publicadas:"
  docker port "${CONTAINER_NAME}" || true

  echo ""
  echo "Últimos logs:"
  docker logs --tail=100 "${CONTAINER_NAME}"

  exit 1
}

function create_or_update_app_user() {
  echo "Criando/atualizando usuário ${APP_USER} no PDB ${PDB_NAME}..."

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

GRANT CREATE SESSION TO ${APP_USER};
GRANT CREATE TABLE TO ${APP_USER};
GRANT CREATE SEQUENCE TO ${APP_USER};
GRANT CREATE VIEW TO ${APP_USER};
GRANT CREATE PROCEDURE TO ${APP_USER};
GRANT CREATE TRIGGER TO ${APP_USER};

EXIT;
SQL

  echo "Usuário ${APP_USER} pronto."
}

function up() {
  start_container
  wait_for_oracle_instance
  wait_for_pdb
  wait_for_host_listener
  create_or_update_app_user
  wait_for_host_listener

  echo ""
  echo "Ambiente local pronto."
  echo "JDBC URL: jdbc:oracle:thin:@localhost:${HOST_PORT}/${PDB_NAME}"
  echo "Usuário: ${APP_USER}"
  echo "Senha: ${APP_PASSWORD}"

  echo ""
  echo "Portas publicadas:"
  docker port "${CONTAINER_NAME}" || true

  echo ""
  echo "Teste de conexão:"
  echo "  ./dev.sh sql"
}

function down() {
  if container_exists; then
    echo "Removendo container ${CONTAINER_NAME}..."
    docker rm -f "${CONTAINER_NAME}"
    echo "Container removido."
  else
    echo "Container ${CONTAINER_NAME} não existe."
  fi
}

function restart() {
  down
  up
}

function logs() {
  if ! container_exists; then
    echo "Container ${CONTAINER_NAME} não existe."
    exit 1
  fi

  docker logs -f "${CONTAINER_NAME}"
}

function status() {
  docker ps -a --filter "name=${CONTAINER_NAME}"
}

function sql() {
  if ! container_exists; then
    echo "Container ${CONTAINER_NAME} não existe. Execute:"
    echo "  ./dev.sh up"
    exit 1
  fi

  if ! container_running; then
    echo "Container ${CONTAINER_NAME} está parado. Iniciando..."
    docker start "${CONTAINER_NAME}"
    wait_for_oracle_instance
    wait_for_pdb
    wait_for_host_listener
  fi

  docker exec -it "${CONTAINER_NAME}" sqlplus "${APP_USER}/${APP_PASSWORD}@localhost:${CONTAINER_PORT}/${PDB_NAME}"
}

function sys() {
  if ! container_exists; then
    echo "Container ${CONTAINER_NAME} não existe. Execute:"
    echo "  ./dev.sh up"
    exit 1
  fi

  if ! container_running; then
    echo "Container ${CONTAINER_NAME} está parado. Iniciando..."
    docker start "${CONTAINER_NAME}"
    wait_for_oracle_instance
    wait_for_pdb
    wait_for_host_listener
  fi

  docker exec -it "${CONTAINER_NAME}" sqlplus / as sysdba
}

case "${1:-}" in
  up)
    up
    ;;
  down)
    down
    ;;
  restart)
    restart
    ;;
  logs)
    logs
    ;;
  status)
    status
    ;;
  sql)
    sql
    ;;
  sys)
    sys
    ;;
  *)
    print_usage
    exit 1
    ;;
esac