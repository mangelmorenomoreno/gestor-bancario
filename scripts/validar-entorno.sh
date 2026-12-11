#!/usr/bin/env bash

set -euo pipefail

validar_servicio() {

    local servicio="$1"
    local puerto="$2"
    local url="http://127.0.0.1:$puerto"
    local disponible=false

    for intento in $(seq 1 36); do

        if curl --fail --silent --show-error --max-time 5 "$url/actuator/health" |
            jq -e '.status == "UP"' > /dev/null; then

            disponible=true
            break

        fi

        sleep 5

    done

    if [[ "$disponible" != "true" ]]; then

        echo "El servicio $servicio no está disponible."
        return 1

    fi

    curl --fail --silent --show-error --max-time 15 "$url/v3/api-docs" |
        jq -e '(.openapi | type == "string")' > /dev/null

    echo "$servicio: health y OpenAPI correctos."

}

validar_servicio gestor-clientes 8081
validar_servicio gestor-cuentas 8082

for servicio in postgres-clientes postgres-cuentas rabbitmq gestor-clientes gestor-cuentas; do

    docker compose ps --status running --services | grep -Fx "$servicio" > /dev/null

done

docker compose ps
