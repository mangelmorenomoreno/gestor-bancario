# Arquitectura

## Enfoque

La solución utiliza una arquitectura hexagonal modular, con un modelo de dominio independiente y una separación explícita entre casos de uso, adaptadores y persistencia. Se mantiene un enfoque pragmático: Spring administra la inyección de dependencias y las transacciones de los casos de uso, pero las reglas del dominio se escriben en Java sin depender del framework.

El repositorio Maven multimódulo facilita la compilación y entrega. Cada servicio genera un ejecutable propio; ninguno depende del artefacto Java ni de la base de datos del otro.

```mermaid
flowchart LR
    API[Consumidor REST] --> C[Gestor Clientes]
    API --> A[Gestor Cuentas]
    C --> DB1[(PostgreSQL clientes)]
    C --> MQ[RabbitMQ]
    MQ --> A
    A --> DB2[(PostgreSQL cuentas)]
```

## Estructura interna

```text
com.gestorbancario.<servicio>/
├── domain/
│   ├── model/
│   ├── enums/
│   ├── exception/
│   └── event/                # Cuando aplique
├── crosscutting/
│   ├── domain/
│   │   ├── common/
│   │   ├── request/
│   │   └── response/
│   ├── messages/
│   └── persistence/
│       └── <entidad>/
│           ├── entity/
│           ├── mapper/
│           └── repository/
├── infrastructure/
│   ├── configuration/
│   ├── exception/
│   ├── messaging/
│   └── main/
└── modules/
    └── <funcionalidad>/
        ├── api/              # O consumer, según el adaptador
        ├── mapper/
        ├── usecase/
        │   └── command/      # O query
        └── dataproviders/
            ├── jpa/
            └── messaging/    # Cuando aplique
```

| Paquete | Responsabilidad |
| --- | --- |
| domain | Modelos de negocio, reglas, enumeraciones, excepciones y eventos de dominio. |
| modules/…/api | Adaptador REST, validación del contrato HTTP y construcción de respuestas. |
| modules/…/consumer | Adaptador de entrada para eventos de integración. |
| modules/…/mapper | Conversión entre contratos de entrada/salida y los modelos de aplicación. |
| modules/…/usecase | Orquestación, contratos de entrada y límites transaccionales. |
| modules/…/dataproviders | Interfaces de salida definidas en función del negocio, y sus implementaciones en subpaquetes. |
| crosscutting/domain | DTO de transporte HTTP y contratos de presentación comunes. El nombre histórico del paquete no representa el dominio de negocio. |
| crosscutting/persistence | Entidades JPA, repositorios y mappers de dominio a persistencia. |
| crosscutting/messages | Mensajes de presentación; los códigos de negocio pertenecen al dominio. |
| infrastructure | Configuración Spring, manejo HTTP de excepciones, mensajería técnica y arranque. |

## Dependencias

```mermaid
flowchart TD
    REST[Controller / Consumer] --> UC[Contrato y caso de uso]
    UC --> D[Modelo de dominio]
    UC --> P[Puerto de salida: IDataProvider]
    JPA[DataProvider JPA] -. implementa .-> P
    MSG[Adaptador de mensajería] -. implementa .-> P
    JPA --> R[Repository y Mapper JPA]
    R --> E[Entity JPA]
    JPA --> D
    P --> D
```

- El dominio no importa Spring, JPA, DTO de transporte ni infraestructura.
- Los casos de uso no acceden a repositorios JPA, entidades de persistencia, controladores o implementaciones concretas de los puertos.
- Los contratos de salida son interfaces y no utilizan Request, Response ni tipos JPA.
- Los controladores y consumidores delegan las operaciones en casos de uso; no acceden directamente a persistencia.
- Los mappers de persistencia convierten modelos de dominio y entidades JPA; los mappers de API convierten contratos HTTP.
- Los casos de uso pueden usar Spring para inyección y transacciones. No se pretende eliminar Spring de toda la capa de aplicación.
- Se mantiene un servicio agrupado para operaciones CRUD sencillas; se separan casos de uso cuando una operación tenga reglas o responsabilidades propias.

ArchUnit protege estas dependencias. Las reglas sobre paquetes sin clases funcionales permiten temporalmente una selección vacía durante la fase de estructura inicial. Cuando se incorporen las clases correspondientes se deberán retirar esas excepciones y ampliar la cobertura de las reglas.

## Responsabilidades

| Servicio | Módulos | Base de datos |
| --- | --- | --- |
| gestor-clientes | clientes; Persona forma parte del modelo de Cliente | gestor_clientes |
| gestor-cuentas | cuentas, movimientos, clientes (referencia local), reportes | gestor_cuentas |

Persona no necesita un repositorio ni una API independientes si su ciclo de vida se administra a través de Cliente.

## Modelo y persistencia

Se mantendrán representaciones independientes: Persona/PersonaEntity, Cliente/ClienteEntity, Cuenta/CuentaEntity y Movimiento/MovimientoEntity. La herencia solicitada se reflejará en el dominio y en el modelo JPA.

Las entidades JPA no expondrán setters generales ni usarán Lombok @Data. Los importes monetarios serán BigDecimal con precisión NUMERIC(19,2); se rechazará una escala incompatible en vez de redondear silenciosamente. Los números de cuenta se representarán como String.

Flyway administrará el esquema de cada servicio; Hibernate se configura con ddl-auto: validate. El esquema inicial, sus restricciones e índices se describen en [Modelo de datos](modelo-datos.md).

### Movimientos

El registro del movimiento y la actualización de saldo se harán en una única transacción local. El caso de uso solicitará la cuenta mediante un puerto de datos que permita un bloqueo pesimista de escritura. No se permitirá saldo negativo, modificación directa del saldo disponible ni movimientos de valor cero.

Se propone conservar los movimientos originales y corregirlos mediante una reversión y un nuevo registro en una misma transacción, con referencia al movimiento corregido. La corrección deberá validar el saldo resultante, evitar correcciones duplicadas y mantener los saldos históricos de los registros originales. Se definirá el contrato REST de esta operación durante su implementación.

La idempotencia de solicitudes de escritura se definirá mediante una clave de operación y restricciones únicas. Las decisiones sobre fecha de operación, moneda y estado de cuenta quedarán documentadas con el modelo.

### Excepciones y presentación

El dominio expresa los errores con excepciones y códigos funcionales. El GlobalExceptionHandler traduce las excepciones a respuestas HTTP sin devolver trazas internas. Para saldo insuficiente se utiliza el mensaje exacto "Saldo no disponible" con HTTP 422. Las respuestas exitosas se construyen en la API con ApiResponse; para errores se utiliza ProblemDetail. Los casos de uso no retornan ApiResponse.

El adaptador ClaveDataProvider implementa el puerto IClaveDataProvider con BCrypt. ClienteService utiliza ese contrato; no se expondrán contraseñas ni hashes en respuestas o eventos.

## Comunicación asincrónica

Se utiliza RabbitMQ con Spring AMQP. No se comparte una biblioteca Java entre los servicios; el contrato de integración se expresa como JSON versionado.

```mermaid
flowchart LR
    U[Operación sobre Cliente] --> TX[Transacción Cliente + Outbox]
    TX --> O[Publicador Outbox]
    O --> E[Exchange clientes.events]
    E --> Q[Cola cuentas.clientes.queue]
    Q --> C[Consumidor]
    C --> I[Transacción Inbox + ClienteReferencia]
    Q -. errores tras reintentos .-> D[DLQ]
```

Diseño de mensajería:

- Exchange de tipo topic, durable: clientes.events.
- Cola durable: cuentas.clientes.queue. Routing keys: cliente.creado, cliente.actualizado y cliente.eliminado.
- El evento incluye eventId (UUID), eventType, schemaVersion, aggregateVersion, occurredAt y los datos mínimos de referencia del cliente (identificador, nombre y estado). La versión del agregado es diferente de la versión del contrato.
- El evento se guarda en Outbox en la misma transacción que el cambio de cliente. El publicador marca el registro como publicado únicamente después de confirmar el envío y verificar que el mensaje fue enrutado.
- La proyección local y el identificador del evento procesado (Inbox) se guardan en una misma transacción antes de confirmar el consumo. Una restricción única y la versión del agregado permiten tratar duplicados y eventos fuera de orden.
- La entrega está diseñada para ser al menos una vez, con consumo idempotente; no se promete entrega exactamente una vez.
- El consumidor utiliza tres intentos y una DLQ. Los eventos de clientes se envían como una instantánea de la referencia para poder aplicar versiones posteriores sin depender de todos los eventos previos.
- La creación o reactivación de una cuenta requiere una referencia local de cliente activo. Si todavía no se ha sincronizado, la API devuelve HTTP 409 con CLIENTE_NO_SINCRONIZADO, permitiendo reintentar. La inactivación no borrará el historial bancario.

La topología, Outbox, Inbox y los componentes de publicación y consumo están implementados. Consultar [Comunicación asincrónica](comunicacion-asincronica.md) para conocer su configuración, comportamiento y límites. Las pruebas con RabbitMQ y PostgreSQL aún deben ejecutarse en test.

## Reportes

Se utilizan modelos tipados y consultas JPA, evitando Map<String, Object> como contrato de negocio. El rango inclusivo de fechas se convierte en un intervalo semiabierto [inicio, fin exclusivo) en la zona America/Bogota. La transacción de lectura utiliza aislamiento REPEATABLE_READ para obtener una vista consistente de los saldos y movimientos.

El reporte distingue el saldo inicial, los saldos de apertura y cierre del período, el saldo disponible actual y el saldo después de cada movimiento. Incluye cuentas sin movimientos. Se consulta la última operación anterior al período por cuenta mediante DISTINCT ON de PostgreSQL y se obtiene el historial del período en una consulta conjunta, sin una consulta por cada cuenta. Consultar [Estados de cuenta](reportes.md).

## Pruebas

Las pruebas siguen la estructura de paquetes de producción:

```text
src/test/java/com/gestorbancario/<servicio>/
├── architecture/
├── domain/
├── modules/
└── integration/
    ├── api/
    ├── persistence/
    ├── messaging/
    └── concurrency/          # Gestor Cuentas
```

- JUnit y Mockito: modelos y casos de uso.
- ArchUnit: reglas de dependencias.
- Testcontainers: PostgreSQL y RabbitMQ reales.
- Maven Surefire: pruebas unitarias y de arquitectura (*Test).
- Maven Failsafe: pruebas de integración (*IT).
- JaCoCo: cobertura de pruebas unitarias y de integración.
- GitHub Actions: validaciones progresivas por rama de destino del PR.
- Postman: validación funcional de los endpoints.

Cada servicio tiene una prueba de arranque que consulta /actuator/health con PostgreSQL y RabbitMQ en Testcontainers. Se incorpora una prueba del mensaje de saldo insuficiente. Estas pruebas están pendientes de ejecución; no sustituyen las pruebas funcionales F5 y F6 requeridas por la evaluación.

## Estado de implementación

La estructura, dependencias, reglas de arquitectura, pruebas iniciales y configuración del entorno están en el PR de estructura inicial. Se incorporan modelos de negocio, entidades JPA, mappers, repositorios y migraciones iniciales. Se incorporaron los contratos comunes REST, el manejo HTTP de excepciones, OpenAPI y el adaptador BCrypt. El módulo de clientes incorpora ClienteController, ClienteService, IClienteDataProvider, ClienteDataProvider y ClienteApiMapper. Se incorporan Outbox, Inbox y sincronización de clientes con RabbitMQ. El módulo de cuentas incorpora sus controladores, casos de uso y proveedores de datos, con consulta de referencias locales y bloqueo durante actualizaciones. El módulo de movimientos incorpora registro, consulta y corrección con transacciones, bloqueo pesimista e idempotencia. Se incorpora el reporte de estado de cuenta con su controlador, servicio, proveedor de datos y pruebas. La integración continua y la publicación de imágenes se describen en [Integración continua y entornos](integracion-continua.md). La estructura inicial, el modelo de datos, los componentes transversales, la gestión de clientes, la comunicación asincrónica, la gestión de cuentas y los movimientos superaron la validación de develop. Las pruebas de integración siguen pendientes de ejecutar en test.
