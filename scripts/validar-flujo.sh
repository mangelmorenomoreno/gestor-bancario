#!/usr/bin/env bash
set -euo pipefail

mkdir -p target/ci

npx --yes newman@6.2.1 run postman/GestorBancario.postman_collection.json \
    -e postman/GestorBancario.local.postman_environment.json \
    --delay-request 1000 --timeout-request 10000 --bail \
    --reporters cli,junit --reporter-junit-export target/ci/postman.xml

# Comprueba que la actualización e inactivación también llegaron a la referencia local.
for intento in $(seq 1 30); do

    referencia="$(docker compose exec -T postgres-cuentas sh -c '
        psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Atc "
            SELECT nombre || chr(124) || estado::text
            FROM cliente_referencia
            WHERE cliente_id = '\''CLI-004'\'';
        "
    ')"

    pendientes="$(docker compose exec -T postgres-clientes sh -c '
        psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Atc "
            SELECT count(*) FROM outbox WHERE publicado_en IS NULL;
        "
    ')"

    if [[ "$referencia" == "Cliente actualizado|false" && "$pendientes" == "0" ]]; then
        echo "Sincronización de actualización e inactivación correcta."
        exit 0
    fi

    sleep 2

done

echo "No se completó la sincronización de clientes."
exit 1
