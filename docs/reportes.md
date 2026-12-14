# Estados de cuenta

El requerimiento F4 se implementa en Gestor Cuentas. Se consulta la referencia local del cliente; no se realizan solicitudes HTTP a Gestor Clientes.

## Consulta

```http
GET /api/reportes?fecha=2022-02-08,2022-02-10&cliente=CLI-002
```

Los parámetros son obligatorios:

| Parámetro | Descripción |
| --- | --- |
| cliente | Código público del cliente, no su clave interna. |
| fecha | Dos fechas ISO yyyy-MM-dd, separadas por coma. |

Ambas fechas se incluyen en el período. La zona horaria es America/Bogota (UTC-05:00 en el ejemplo). El servicio consulta desde la medianoche del primer día hasta la medianoche posterior al último día, excluyendo esta última.

## Respuesta

Ejemplo ilustrativo basado en Marianela Montalvo, con los datos del enunciado:

```json
{
    "code": "FOUND",
    "message": "Consulta realizada",
    "success": true,
    "data": {
        "clienteId": "CLI-002",
        "cliente": "Marianela Montalvo",
        "fechaInicio": "2022-02-08",
        "fechaFin": "2022-02-10",
        "cuentas": [
            {
                "numeroCuenta": "225487",
                "tipoCuenta": "CORRIENTE",
                "estado": true,
                "saldoInicial": 100.00,
                "saldoInicioPeriodo": 100.00,
                "saldoFinPeriodo": 700.00,
                "saldoDisponible": 700.00,
                "movimientos": [
                    {
                        "id": 1,
                        "fecha": "2022-02-10T12:00:00Z",
                        "tipoMovimiento": "DEPOSITO",
                        "valor": 600.00,
                        "saldoDisponible": 700.00,
                        "claseMovimiento": "NORMAL",
                        "movimientoOrigenId": null
                    }
                ]
            },
            {
                "numeroCuenta": "496825",
                "tipoCuenta": "AHORROS",
                "estado": true,
                "saldoInicial": 540.00,
                "saldoInicioPeriodo": 540.00,
                "saldoFinPeriodo": 0.00,
                "saldoDisponible": 0.00,
                "movimientos": [
                    {
                        "id": 2,
                        "fecha": "2022-02-08T12:00:00Z",
                        "tipoMovimiento": "RETIRO",
                        "valor": -540.00,
                        "saldoDisponible": 0.00,
                        "claseMovimiento": "NORMAL",
                        "movimientoOrigenId": null
                    }
                ]
            }
        ]
    },
    "timestamp": "2026-12-10T22:00:00Z"
}
```

## Interpretación de los saldos

- saldoInicial: importe registrado al crear la cuenta.
- saldoInicioPeriodo: saldo del último movimiento anterior al rango o saldo inicial si no existe.
- saldoFinPeriodo: saldo del último movimiento dentro del rango o saldo de apertura si no hubo movimientos.
- saldoDisponible: saldo actual al consultar el reporte.
- saldoDisponible de cada movimiento: saldo inmediatamente posterior a ese movimiento.

Se incluyen todas las cuentas actualmente registradas del cliente, incluso las inactivas o sin movimientos en el período. Un cliente sin cuentas devuelve una lista vacía. Los movimientos se ordenan por fecha e identificador dentro de cada cuenta; las cuentas por número de cuenta. Los reversos y correcciones se conservan para mostrar el historial contable.

El modelo no registra fecha de apertura ni historial del estado, tipo de cuenta o nombre del titular. Por ello, el reporte utiliza los datos actuales de identificación de la cuenta y cliente, y no afirma reconstruir su existencia o estado exacto en fechas históricas. Se documenta esta decisión para permitir reproducir las fechas del enunciado sobre cuentas nuevas.

## Consistencia y consultas

ReporteService ejecuta una transacción de lectura REPEATABLE_READ. ReporteDataProvider consulta las cuentas, el último movimiento anterior al período de cada cuenta mediante DISTINCT ON, y los movimientos del rango mediante JPQL. Se aprovechan los índices de cliente y de cuenta, fecha e id. No se carga el historial completo previo ni se consulta el historial de cada cuenta individualmente. El reporte no está paginado; para historiales extensos conviene limitar el período solicitado.

## Errores

| HTTP | Código |
| --- | --- |
| 400 | SOLICITUD_INVALIDA (parámetros ausentes, formato incorrecto o rango invertido). |
| 404 | CLIENTE_NO_ENCONTRADO (cliente no presente en la referencia local). |

## Pruebas

ReporteServiceTest cubre el ejemplo del enunciado, saldos históricos, cuentas sin operaciones, cliente inactivo y validación de parámetros. ReporteControllerTest comprueba el contrato HTTP. ReporteApiIT utiliza PostgreSQL y RabbitMQ con Testcontainers y verifica el ejemplo de Marianela, el aislamiento por cliente, los límites inclusivos del período y las cuentas sin movimientos.

La validación completa de la versión de aplicación del 14 de diciembre de 2026 finalizó correctamente: [GitHub Actions](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982). El JSON anterior describe el contrato, no es una captura de una ejecución.
