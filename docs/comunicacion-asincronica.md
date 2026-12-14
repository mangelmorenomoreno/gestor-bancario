# Comunicación asincrónica

Gestor Clientes publica eventos de creación, actualización e inactivación. Gestor Cuentas conserva una referencia local del cliente sin realizar consultas HTTP al otro servicio ni acceder a su base de datos.

## Topología

| Componente | Nombre |
| --- | --- |
| Exchange topic | clientes.events |
| Cola durable | cuentas.clientes.queue |
| Exchange de errores | clientes.events.dlx |
| Cola de errores | cuentas.clientes.dlq |

Las dos aplicaciones declaran la misma topología. Se utilizan las claves cliente.creado, cliente.actualizado y cliente.eliminado. Los mensajes son JSON persistentes, sin dependencias Java compartidas.

## Contrato del evento

```json
{
    "eventId": "6bd8917f-d347-4c06-9bcd-1c0c4fa67d11",
    "eventType": "cliente.creado",
    "schemaVersion": 1,
    "aggregateVersion": 0,
    "occurredAt": "2026-12-10T22:00:00Z",
    "id": 1,
    "clienteId": "CLI-001",
    "nombre": "Jose Lema",
    "estado": true
}
```

eventId identifica de forma única el mensaje. schemaVersion identifica el contrato y aggregateVersion corresponde a la versión persistida del cliente. id es la clave interna del agregado; clienteId es el código de negocio. El evento es una instantánea completa de la referencia local, no un conjunto de cambios parciales. No se incluyen contraseñas, hashes, identificación, teléfono ni dirección.

## Publicación

```mermaid
flowchart LR
    A[ClienteService] --> B[Transacción cliente y outbox]
    B --> C[OutboxJob]
    C --> D[OutboxPublisher]
    D --> E[RabbitMQ]
    E --> F[Confirmación]
    F --> D
```

ClienteService registra el evento dentro de la misma transacción que guarda el cliente. El puerto IEventoClienteDataProvider separa la aplicación de la persistencia. El evento utiliza la versión del cliente después del flush. Una actualización sin cambios persistidos no genera un nuevo evento; una eliminación repetida de un cliente inactivo tampoco.

OutboxJob consulta hasta 20 registros por ejecución, uno por transacción. El bloqueo FOR UPDATE SKIP LOCKED permite que otros publicadores no seleccionen simultáneamente el mismo registro. OutboxPublisher espera hasta cinco segundos por la confirmación de RabbitMQ y comprueba que no haya devolución por falta de ruta. Solo entonces marca el evento como publicado.

Si ocurre un fallo, reprograma el envío con espera creciente de 5 segundos hasta 5 minutos. Conserva el registro y contabiliza intentos para poder recuperar la comunicación. Se puede desactivar temporalmente el job con gestor.outbox.enabled=false. El intervalo configurable por defecto es de 1000 milisegundos (gestor.outbox.delay-ms).

La migración V2 crea eventos iniciales para clientes que ya existían antes de la instalación del Outbox.

## Consumo

```mermaid
flowchart LR
    A[RabbitMQ] --> B[ClienteConsumer]
    B --> C[SincronizarClienteUseCase]
    C --> D[Transacción inbox y cliente referencia]
    D --> E[Confirmación del consumo]
    B -. Fallo .-> F[DLQ]
```

El consumidor valida el contrato y la clave de enrutamiento. El caso de uso registra el eventId mediante INSERT ON CONFLICT DO NOTHING. Si ya existe, termina sin aplicar de nuevo el evento.

El proveedor de datos actualiza la referencia mediante un upsert condicionado por la versión. Una instantánea antigua no modifica una nueva, incluso si se recibe después. Inbox y referencia se guardan en la misma transacción; ante un error se revierten ambos cambios. Spring confirma el mensaje una vez que el procesamiento termina correctamente.

La configuración del listener contempla tres intentos con espera inicial de un segundo y multiplicador dos. Los mensajes que agotan los intentos se rechazan y llegan a la cola de errores, en lugar de quedar en un ciclo de reenvíos.

## Consistencia y límites

- La publicación y la entrega pueden repetirse si hay un fallo entre la confirmación de RabbitMQ y el commit de Outbox. Inbox y la versión del agregado controlan esos duplicados.
- La creación de clientes no depende de que RabbitMQ esté disponible en ese instante: el evento queda persistido para envío posterior.
- La referencia de cuentas es eventualmente consistente. La API de cuentas verifica la existencia y estado de la referencia local al crear o reactivar una cuenta; la información puede tardar en llegar. Si la referencia no existe, devuelve 409 CLIENTE_NO_SINCRONIZADO.
- No se promete entrega exactamente una vez, ni orden global de eventos.
- La cola de errores y las tablas de mensajería deben supervisarse. El reproceso operativo y la limpieza periódica de registros históricos no se automatizan en esta fase.
- Las pruebas unitarias cubren confirmación, fallo de publicación, validación de mensajes y duplicados. Las pruebas de integración cubren publicación real, rollback, recepción fuera de orden y envío a DLQ. La validación completa de la versión de aplicación del 14 de diciembre de 2026 finalizó correctamente: [GitHub Actions](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982).

## Consultas de diagnóstico

En la base gestor_clientes:

```sql
SELECT event_id, event_type, intentos, proximo_intento
FROM outbox
WHERE publicado_en IS NULL
ORDER BY proximo_intento;
```

En gestor_cuentas:

```sql
SELECT event_id, procesado_en
FROM inbox
ORDER BY procesado_en DESC;

SELECT id, cliente_id, nombre, estado, version
FROM cliente_referencia
ORDER BY id;
```

El panel de RabbitMQ del entorno Docker está disponible localmente en http://localhost:15672.
