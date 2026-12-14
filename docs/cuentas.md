# Gestión de cuentas

Base URL local: `http://localhost:8082/api/cuentas`.

| Método | Ruta | Resultado |
| --- | --- | --- |
| POST | /api/cuentas | Crea una cuenta, HTTP 201 con Location. |
| GET | /api/cuentas?page=0&size=20 | Lista cuentas, HTTP 200. |
| GET | /api/cuentas?clienteId=CLI-001 | Filtra por código de cliente, HTTP 200. |
| GET | /api/cuentas/{numeroCuenta} | Consulta una cuenta, HTTP 200. |
| PUT | /api/cuentas/{numeroCuenta} | Actualiza tipo y estado, HTTP 200. |
| PATCH | /api/cuentas/{numeroCuenta} | Actualiza campos concretos, HTTP 200. |

No se implementa DELETE de cuentas porque la prueba solicita CRU y se debe preservar el historial.

## Creación

```json
{
    "numeroCuenta": "478758",
    "clienteId": "CLI-001",
    "tipoCuenta": "AHORROS",
    "saldoInicial": 2000,
    "estado": true
}
```

El código de cliente debe corresponder a un cliente activo sincronizado mediante RabbitMQ. El número de cuenta es único y se representa como texto de 1 a 30 dígitos para conservar ceros a la izquierda. Los tipos permitidos son AHORROS y CORRIENTE. El saldo inicial debe ser mayor o igual a cero, con hasta dos decimales y precisión máxima de 19 dígitos.

La cuenta comienza con saldo disponible igual al inicial. No se recibe un saldo disponible como campo de entrada.

Ejemplo de respuesta (ilustrativo):

```json
{
    "code": "CREATED",
    "message": "Registro creado",
    "success": true,
    "data": {
        "id": 1,
        "numeroCuenta": "478758",
        "clienteId": "CLI-001",
        "cliente": "Jose Lema",
        "tipoCuenta": "AHORROS",
        "saldoInicial": 2000.00,
        "saldoDisponible": 2000.00,
        "estado": true
    },
    "timestamp": "2026-12-10T22:00:00Z"
}
```

## Consulta y actualización

El listado comienza en la página cero y admite tamaños entre 1 y 100. Devuelve una lista ordenada por id; no incluye el total. El filtro clienteId es opcional y utiliza el código público, no la clave interna de la referencia.

PUT requiere tipoCuenta y estado. PATCH permite enviar uno de ellos; los campos omitidos o null conservan su valor.

```json
{
    "tipoCuenta": "CORRIENTE",
    "estado": true
}
```

El número, titular y saldo inicial son inmutables. Si se envían durante una actualización deben coincidir con sus valores actuales. No se permite editar el saldo disponible mediante estos endpoints. Las operaciones de movimientos son las únicas que alteran dicho saldo.

Al crear o reactivar una cuenta se verifica el cliente activo bajo bloqueo de lectura de la referencia local. La actualización de la cuenta usa bloqueo pesimista de escritura y una transacción. Los estados de los clientes y las cuentas son independientes; inactivar un cliente no elimina ni inactiva automáticamente sus cuentas existentes. Los movimientos requieren que la cuenta esté activa; no se bloquean por el estado del cliente, para permitir operar sobre cuentas existentes. Esta decisión puede revisarse si se exige una política de bloqueo del titular.

## Errores

| HTTP | Código |
| --- | --- |
| 400 | ERROR_VALIDACION o SOLICITUD_INVALIDA |
| 404 | CUENTA_NO_ENCONTRADA |
| 409 | CUENTA_DUPLICADA, CLIENTE_INACTIVO, CLIENTE_NO_SINCRONIZADO o CONFLICTO |

Si el cliente todavía no existe en la referencia local, se puede reintentar cuando el evento se haya sincronizado. No se realiza una consulta directa a Gestor Clientes.

## Pruebas

CuentaServiceTest cubre creación, consultas, duplicados, referencia local activa y preservación de saldos. CuentaControllerTest comprueba las respuestas REST y las validaciones. CuentaApiIT utiliza PostgreSQL y RabbitMQ con Testcontainers, envía un evento real al consumidor y valida creación, consulta y actualización de cuentas.

La validación completa de la versión de aplicación del 14 de diciembre de 2026 finalizó correctamente: [GitHub Actions](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982). Los ejemplos del documento describen el contrato y no constituyen evidencia de una ejecución.
