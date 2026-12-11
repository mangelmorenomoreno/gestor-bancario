# Modelo de datos

## Gestor Clientes

```mermaid
erDiagram
    PERSONA ||--|| CLIENTE : herencia
    PERSONA {
        bigint id PK
        varchar nombre
        varchar genero
        int edad
        varchar identificacion UK
        varchar direccion
        varchar telefono
        bigint version
    }
    CLIENTE {
        bigint id PK,FK
        varchar cliente_id UK
        varchar clave_hash
        boolean estado
    }
```

Persona y Cliente tienen modelos de dominio separados de JPA. Cliente hereda de Persona; Hibernate utiliza JOINED y ambas tablas comparten la clave primaria. La identificación de la persona y el código de cliente son únicos. El código de cliente es un identificador de negocio distinto de la clave primaria.

El campo clave_hash se reserva para almacenar el hash de la contraseña. El servicio de clientes será responsable de generarlo con BCrypt; el modelo no recibe ni cifra una contraseña original. La versión permite controlar cambios concurrentes y servirá como base del versionamiento de eventos. Se utilizará la versión persistida después de hacer flush cuando se incorpore la publicación de eventos.

## Gestor Cuentas

```mermaid
erDiagram
    CLIENTE_REFERENCIA ||--o{ CUENTA : pertenece
    CUENTA ||--o{ MOVIMIENTO : registra
    CLIENTE_REFERENCIA {
        bigint id PK
        varchar cliente_id UK
        varchar nombre
        boolean estado
        bigint version
    }
    CUENTA {
        bigint id PK
        bigint cliente_id FK
        varchar numero_cuenta UK
        varchar tipo_cuenta
        numeric saldo_inicial
        numeric saldo_disponible
        boolean estado
    }
    MOVIMIENTO {
        bigint id PK
        bigint cuenta_id FK
        timestamptz fecha
        varchar tipo_movimiento
        numeric valor
        numeric saldo
    }
```

ClienteReferencia es una proyección local de los datos mínimos del cliente. Su identificador corresponde al del servicio de clientes, pero no existe una clave foránea entre bases de datos. La cuenta referencia únicamente la tabla local y el movimiento referencia a su cuenta. Los eventos de RabbitMQ actualizan la proyección mediante Inbox y control de versión. Las migraciones V2 incorporan las tablas outbox e inbox; consultar [Comunicación asincrónica](comunicacion-asincronica.md).

Las relaciones JPA son ManyToOne con carga LAZY, sin borrado en cascada. El dominio solo utiliza identificadores para relacionar los modelos.

## Reglas

- La cuenta comienza con saldo disponible igual al saldo inicial.
- Los importes se almacenan en NUMERIC(19,2); el dominio rechaza importes que requieran redondeo o superen la precisión.
- Un depósito es positivo y un retiro es negativo. No se aceptan movimientos de valor cero.
- El saldo inicial no cambia al registrar movimientos. No se permiten sobregiros ni movimientos en cuentas inactivas.
- El dominio construye el movimiento con el saldo resultante; la persistencia de ambos cambios se realizará en el caso de uso transaccional.
- El repositorio permite obtener una cuenta con bloqueo pesimista. El módulo de movimientos utiliza el bloqueo e incorpora una prueba de concurrencia con transacciones independientes.
- Se conserva el número de cuenta y el teléfono como texto para preservar ceros a la izquierda.
- Los movimientos usan Instant y TIMESTAMP WITH TIME ZONE. El rango del reporte y su zona horaria se acordarán en la fase de reportes.
- Los índices permiten consultar cuentas por cliente y movimientos por cuenta, fecha e identificador.
- La actualización histórica, reversión y claves de idempotencia se incorporarán en migraciones posteriores. No se implementa borrado de movimientos.

## Validación

Los modelos se prueban con JUnit sin Spring. Las pruebas de repositorio con Testcontainers comprueban las migraciones, la herencia, las relaciones, la unicidad y restricciones de saldo.

La base de datos no sustituye las reglas del dominio ni garantiza por sí sola la consistencia del historial; la transacción que registra el movimiento y actualiza el saldo aún debe implementarse.

## Decisiones

La prueba no especifica longitudes, catálogo de género, escala monetaria, zona horaria ni formato del identificador interno. Las longitudes, los valores MASCULINO, FEMENINO, OTRO, NO_ESPECIFICADO, la escala de dos decimales y los identificadores BIGINT son decisiones del modelo. Se utilizan identificadores ficticios para las pruebas.

La migración V3 agrega clase_movimiento, movimiento_origen_id y operacion_id. Las restricciones únicas por cuenta y clave de operación, y por origen y clase, protegen la idempotencia y la corrección del historial. Consultar [Movimientos bancarios](movimientos.md).
