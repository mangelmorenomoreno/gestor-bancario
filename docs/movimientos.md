# Movimientos bancarios

Base URL: `http://localhost:8082/api/movimientos`.

| Método | Ruta | Resultado |
| --- | --- | --- |
| POST | /api/movimientos | Registra depósito o retiro, HTTP 201. |
| GET | /api/movimientos | Consulta paginada, HTTP 200. |
| GET | /api/movimientos?numeroCuenta=478758 | Filtra movimientos de una cuenta, HTTP 200. |
| GET | /api/movimientos/{id} | Consulta por identificador, HTTP 200. |
| PUT | /api/movimientos/{id} | Corrige un movimiento, HTTP 200. |
| PATCH | /api/movimientos/{id} | Corrige el valor, HTTP 200. |

La prueba solicita CRU, por lo que no se implementa DELETE.

## Registro

```json
{
    "numeroCuenta": "478758",
    "tipoMovimiento": "RETIRO",
    "valor": -575,
    "fecha": "2022-02-10T12:00:00Z"
}
```

valor y numeroCuenta son obligatorios. tipoMovimiento se deduce del signo si se omite; si se proporciona debe coincidir. Los depósitos son positivos, los retiros negativos y no se admite cero. Se utiliza BigDecimal con precisión 19 y escala 2.

fecha es opcional, en formato ISO-8601 con zona, y se utiliza la fecha actual si se omite. No se aceptan fechas futuras ni anteriores al último movimiento de la misma cuenta. Los registros con igual fecha se ordenan por id; la precisión almacenada es de microsegundos. Esta decisión evita reescribir saldos históricos, y permite reproducir los ejemplos del enunciado con fechas pasadas en cuentas nuevas.

El saldo inicial se conserva. La cuenta debe estar activa. El estado del cliente no impide operar sobre una cuenta existente. La aplicación adquiere un bloqueo pesimista de la cuenta y guarda el saldo y el movimiento dentro de una transacción. No se acepta un saldo proporcionado por el consumidor.

Ejemplo ilustrativo de resultado:

```json
{
    "code": "CREATED",
    "message": "Registro creado",
    "success": true,
    "data": {
        "id": 1,
        "numeroCuenta": "478758",
        "fecha": "2022-02-10T12:00:00Z",
        "tipoMovimiento": "RETIRO",
        "valor": -575.00,
        "saldo": 1425.00,
        "claseMovimiento": "NORMAL",
        "movimientoOrigenId": null,
        "operacionId": "retiro-1"
    },
    "timestamp": "2026-12-10T22:00:00Z"
}
```

## Corrección

PUT o PATCH recibe el nuevo valor, y opcionalmente fecha, tipoMovimiento y numeroCuenta (debe coincidir con la cuenta original). No se modifica ni elimina el registro original. Se crea un reverso por el valor opuesto y un movimiento nuevo con el valor corregido.

Ejemplo: saldo inicial 2000, retiro original -500, saldo 1500. Se corrige a -300:

| Clase | Valor | Saldo |
| --- | ---: | ---: |
| NORMAL | -500 | 1500 |
| REVERSO | +500 | 2000 |
| CORRECCION | -300 | 1700 |

Se guardan ambos registros y el nuevo saldo en una transacción. Si cualquiera de los pasos deja saldo negativo, se rechaza toda la corrección, incluso si el saldo final combinado sería positivo. No se puede corregir un reverso ni corregir dos veces el mismo registro; la corrección nueva puede corregirse posteriormente. La API devuelve el registro de CORRECCION, con movimientoOrigenId apuntando al original. El historial incluye las tres clases.

## Idempotencia

El encabezado Idempotency-Key es opcional para POST, PUT y PATCH. Admite entre 1 y 80 caracteres alfanuméricos, guion y guion bajo. Si se omite, se genera un UUID. Se devuelve operacionId en el resultado.

Al repetir una petición con la misma clave, cuenta, clase, origen, valor y fecha explícita (si se envía), se devuelve el resultado original, sin modificar el saldo. Si se omite la fecha en el reintento se conserva la del movimiento registrado. Reutilizar la clave con otros datos devuelve 409. La clave se comprueba bajo bloqueo de cuenta y existe una restricción única en PostgreSQL.

POST conserva HTTP 201 y Location también en una repetición; PUT/PATCH conservan HTTP 200. El cliente debe suministrar la misma clave para reintentar de forma segura, pues sin ella no puede distinguirse una operación nueva de una repetida.

## Errores

| HTTP | Código funcional |
| --- | --- |
| 400 | ERROR_VALIDACION, SOLICITUD_INVALIDA o MOVIMIENTO_INVALIDO |
| 404 | CUENTA_NO_ENCONTRADA o MOVIMIENTO_NO_ENCONTRADO |
| 409 | OPERACION_DUPLICADA, MOVIMIENTO_YA_CORREGIDO, FECHA_MOVIMIENTO_INVALIDA o CONFLICTO |
| 422 | SALDO_NO_DISPONIBLE o CUENTA_INACTIVA |

El error de saldo insuficiente conserva exactamente el texto "Saldo no disponible" en detail del ProblemDetail.

## Pruebas

MovimientoServiceTest verifica reglas y llamadas de persistencia. MovimientoControllerTest verifica el contrato REST. MovimientoApiIT comprueba los cuatro movimientos del enunciado, saldo insuficiente, idempotencia, corrección, rollback y dos retiros concurrentes que compiten por un saldo de 100. Solo uno de los retiros de 75 debe completarse.

La validación completa de la versión de aplicación del 14 de diciembre de 2026 finalizó correctamente: [GitHub Actions](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982). Los ejemplos de esta documentación no constituyen resultados de ejecución.
