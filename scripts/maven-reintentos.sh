#!/usr/bin/env bash
set -euo pipefail

log="$(mktemp)"
trap 'rm -f "$log"' EXIT

for intento in 1 2 3; do

    opciones=()

    if [[ "$intento" -gt 1 ]]; then
        opciones+=(-U)
    fi

    if mvn "${opciones[@]}" "$@" 2>&1 | tee "$log"; then
        exit 0
    else
        resultado=${PIPESTATUS[0]}
    fi

    if [[ "$resultado" -eq 0 ]]; then
        exit 1
    fi

    # Solo reintentar errores temporales de transferencia de dependencias.
    if [[ "$intento" -eq 3 ]] ||
       ! grep -Eiq 'could not transfer artifact|failed to transfer|transfer failed|could not download|failed to download' "$log" ||
       ! grep -Eiq 'HTTP Status: (429|502|503|504)|status code: (429|502|503|504)|connection reset|connect timed out|read timed out' "$log" ||
       grep -Eiq 'Failures: [1-9]|Errors: [1-9]|COMPILATION ERROR|There are test failures' "$log"; then

        exit "$resultado"

    fi

    espera=$((intento * 30))
    echo "Error temporal al descargar dependencias. Reintento en $espera segundos."
    sleep "$espera"

done
