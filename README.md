# Gestor Bancario

Aplicación desarrollada como prueba técnica de Java y Spring Boot para administrar clientes, cuentas bancarias, depósitos, retiros y estados de cuenta. La solución está compuesta por dos microservicios independientes, con bases de datos relacionales separadas y comunicación asincrónica mediante RabbitMQ.

Los requerimientos F1 a F7 están implementados y fueron validados en GitHub Actions, incluyendo la ejecución de ambos microservicios en Docker.

## Contenido

- [Ejecución con Docker](#ejecución-con-docker)
- [Funcionalidades](#funcionalidades)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Bases de datos](#bases-de-datos)
- [Comunicación entre microservicios](#comunicación-entre-microservicios)
- [API REST](#api-rest)
- [Pruebas](#pruebas)
- [Integración continua](#integración-continua)
- [Entregables](#entregables)

## Tecnologías

| Tecnología | Uso |
| --- | --- |
| Java 21 y Spring Boot 3.5.8 | Desarrollo de los microservicios |
| Maven 3.9 | Gestión de dependencias y compilación multimódulo |
| Spring Data JPA / Hibernate | Persistencia y patrón Repository |
| PostgreSQL 16 / Flyway | Bases de datos y migraciones |
| RabbitMQ 4.1 | Mensajería asincrónica |
| Bean Validation / BCrypt | Validación de solicitudes y protección de contraseñas |
| Lombok / Springdoc OpenAPI | Código y documentación REST |
| JUnit 5, Mockito, ArchUnit y Testcontainers | Pruebas unitarias, de arquitectura e integración |
| JaCoCo, Postman y Newman | Cobertura y pruebas funcionales |
| Docker Compose, GitHub Actions y GHCR | Ejecución, validación y publicación de imágenes |

## Ejecución con Docker

### Requisitos

- Git (o descargar el ZIP del repositorio).
- Docker Engine o Docker Desktop con Docker Compose v2 en ejecución.
- Conexión a Internet para descargar imágenes y dependencias.
- Puertos locales 8081, 8082, 5433, 5434, 5672 y 15672 disponibles.

No es necesario instalar Java, Maven, PostgreSQL ni RabbitMQ en el equipo para utilizar Docker.

### 1. Obtener el proyecto

```bash
git clone https://github.com/mangelmorenomoreno/gestor-bancario.git
cd gestor-bancario
git checkout main
```

Las credenciales locales se toman de los valores predeterminados de Docker Compose. Para personalizarlas, copiar [.env.example](.env.example) a `.env`:

```bash
cp .env.example .env
```

En Windows PowerShell: `Copy-Item .env.example .env`. Este paso es opcional. Las credenciales de ejemplo son exclusivamente de desarrollo local.

### 2. Construir y ejecutar

Desde la raíz del repositorio:

```bash
docker compose config --quiet
docker compose up --build -d
docker compose ps
```

Docker construye los dos ejecutables Java y levanta cinco contenedores: dos PostgreSQL, RabbitMQ y los dos microservicios. Los servicios esperan que sus dependencias estén saludables antes de arrancar. Flyway crea las tablas automáticamente en cada base vacía; no se requiere ejecutar el script SQL manualmente.

### 3. Comprobar los servicios

| Servicio | Dirección desde el equipo |
| --- | --- |
| Gestor Clientes | [Swagger UI](http://localhost:8081/swagger-ui/index.html) · [Health](http://localhost:8081/actuator/health) · [OpenAPI](http://localhost:8081/v3/api-docs) |
| Gestor Cuentas | [Swagger UI](http://localhost:8082/swagger-ui/index.html) · [Health](http://localhost:8082/actuator/health) · [OpenAPI](http://localhost:8082/v3/api-docs) |
| RabbitMQ | [Panel de administración](http://localhost:15672) · AMQP: localhost:5672 |
| PostgreSQL clientes | localhost:5433 / gestor_clientes |
| PostgreSQL cuentas | localhost:5434 / gestor_cuentas |

Los endpoints de salud deben responder con `{"status":"UP"}`. Si un servicio aún está iniciando o no responde, consultar los logs:

```bash
docker compose logs --tail=100 gestor-clientes gestor-cuentas
docker compose logs -f gestor-clientes gestor-cuentas
```

Para PostgreSQL y el panel de RabbitMQ, las credenciales locales por defecto son usuario `gestor` y contraseña `gestor_local`, salvo que se hayan cambiado en `.env`. Los puertos se exponen únicamente en la interfaz local (127.0.0.1).

### 4. Detener el entorno

```bash
docker compose down
```

Los volúmenes conservan las bases de datos y los datos de RabbitMQ. Para repetir las pruebas desde cero, se puede ejecutar `docker compose down -v` y levantar nuevamente el entorno. **Este comando elimina los datos de los volúmenes del proyecto; utilizarlo solo en un entorno de pruebas descartable.**

### Alternativa: ejecutar imágenes de GHCR

La última versión de aplicación validada y publicada corresponde al commit `1eaf1496b76bd6aa7abf8ef0d18c6b20a5d68b2d`. Está disponible con el tag `latest` y el tag asociado al commit `sha-1eaf1496b76bd6aa7abf8ef0d18c6b20a5d68b2d`.

Si ambos paquetes permiten lectura pública, no se necesita autenticación. Si GHCR devuelve un error de permisos, iniciar sesión con una cuenta autorizada mediante `docker login ghcr.io` y un token con permiso de lectura de paquetes. La construcción local del paso 2 no depende del acceso a estos paquetes.

```bash
docker compose -f docker-compose.yml -f docker-compose.ghcr.yml pull
docker compose -f docker-compose.yml -f docker-compose.ghcr.yml up -d --no-build
```

Para fijar la versión validada, agregar a `.env`:

```dotenv
GESTOR_IMAGE_TAG=sha-1eaf1496b76bd6aa7abf8ef0d18c6b20a5d68b2d
```

Establecer esta variable antes de ejecutar los comandos de descarga y arranque. Para detener el entorno usar los mismos archivos Compose:

```bash
docker compose -f docker-compose.yml -f docker-compose.ghcr.yml down
```

## Funcionalidades

| Requerimiento | Implementación | Estado |
| --- | --- | --- |
| F1 | CRUD de clientes; creación, consulta y actualización de cuentas y movimientos | Implementado y validado |
| F2 | Depósitos y retiros con actualización del saldo y registro de transacciones | Implementado y validado |
| F3 | Rechazo de movimientos sin saldo suficiente: Saldo no disponible | Implementado y validado |
| F4 | Estado de cuenta por cliente y rango de fechas | Implementado y validado |
| F5 | Pruebas unitarias del dominio Cliente y demás módulos | Implementado y validado |
| F6 | Pruebas de integración con PostgreSQL y RabbitMQ | Implementado y validado |
| F7 | Construcción y ejecución del entorno Docker | Implementado y validado |

### Gestor Clientes

Administra Persona y Cliente mediante un único ciclo de vida. Permite crear, consultar, actualizar e inactivar clientes. La eliminación es lógica; no se pierde el historial. Las contraseñas se protegen con BCrypt y no se incluyen en las respuestas ni en los eventos.

### Gestor Cuentas

Administra cuentas de ahorros y corrientes, registra depósitos positivos y retiros negativos, controla el saldo disponible y genera reportes. El número de cuenta, titular y saldo inicial se conservan después de la creación. No se permite modificar directamente el saldo disponible.

La corrección de un movimiento registra un reverso y un nuevo movimiento corregido dentro de la misma transacción, sin alterar el registro original. Se utiliza bloqueo pesimista para evitar retiros concurrentes que excedan el saldo y una clave de idempotencia para reintentos seguros.

El estado de cuenta incluye las cuentas del cliente, los saldos de apertura y cierre del período, el saldo actual y el detalle de movimientos. Las fechas son inclusivas en la zona America/Bogota.

## Arquitectura

La solución utiliza arquitectura hexagonal modular, con separación de responsabilidades e inversión de dependencias. Cada servicio tiene su propio ejecutable, modelo, configuración y base de datos; no existe dependencia Java ni acceso directo a tablas del otro microservicio.

```mermaid
flowchart LR
    U[Consumidor REST] --> C["Gestor Clientes :8081"]
    U --> A["Gestor Cuentas :8082"]
    C --> D1[(gestor_clientes)]
    C --> R[RabbitMQ]
    R --> A
    A --> D2[(gestor_cuentas)]
```

### Organización de dependencias

```mermaid
flowchart TD
    API[Controller / Consumer] --> S[Caso de uso]
    S --> D[Modelo de dominio]
    S --> P[Interfaz DataProvider]
    J[DataProvider JPA] -. implementa .-> P
    J --> R[Repository JPA]
    J --> M[Mapper de persistencia]
    R --> E[Entidad JPA]
    E --> DB[(PostgreSQL)]
    M --> D
```

- El dominio contiene las reglas bancarias y no depende de Spring, JPA ni HTTP.
- Los casos de uso coordinan las operaciones mediante contratos y administran los límites transaccionales con Spring.
- Los controladores y consumidores reciben solicitudes y eventos; delegan en los casos de uso.
- Los DataProviders implementan los puertos de salida y aíslan los detalles de persistencia.
- Los repositorios Spring Data JPA ejecutan las consultas; los mappers convierten entidades y modelos sin exponer JPA en la API.
- Las excepciones funcionales se traducen a HTTP mediante un manejador global. ArchUnit comprueba las dependencias entre capas.

### Anotaciones utilizadas

| Componente | Anotación |
| --- | --- |
| Controladores | `@RestController` |
| Servicios de aplicación | `@Service` |
| Repositorios Spring Data y DataProviders JPA | `@Repository` |
| Mappers administrados por Spring y otros componentes | `@Component` |
| Configuración | `@Configuration` |
| Entidades de persistencia | `@Entity` |
| Límites de transacción | `@Transactional` |
| Modelos e interfaces de dominio | Sin anotaciones de Spring |

Los seis repositorios JPA y los siete DataProviders de persistencia tienen `@Repository` de forma explícita. El código no contiene archivos `package-info.java`.

## Estructura del proyecto

```text
gestor-bancario/
├── gestor-clientes/
│   ├── src/main/java/com/gestorbancario/clientes/
│   ├── src/main/resources/
│   ├── src/test/java/
│   ├── Dockerfile
│   └── pom.xml
├── gestor-cuentas/
│   ├── src/main/java/com/gestorbancario/cuentas/
│   ├── src/main/resources/
│   ├── src/test/java/
│   ├── Dockerfile
│   └── pom.xml
├── database/
│   └── BaseDatos.sql
├── docs/
├── postman/
├── scripts/
├── .github/workflows/
├── .env.example
├── docker-compose.yml
├── docker-compose.ghcr.yml
├── pom.xml
└── README.md
```

El POM raíz agrupa los dos módulos. Cada microservicio mantiene una estructura interna equivalente, con los paquetes necesarios para sus responsabilidades:

```text
com.gestorbancario.<servicio>/
├── domain/
│   ├── model/
│   ├── enums/
│   ├── exception/
│   └── event/                    (cuando aplica)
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
        ├── api/                  (o consumer/)
        ├── mapper/
        ├── usecase/
        │   └── command/          (o query/)
        └── dataproviders/
            └── jpa/
```

| Paquete | Responsabilidad |
| --- | --- |
| domain | Modelos, enumeraciones, reglas y excepciones de negocio. |
| crosscutting/domain | DTO Request/Response y formato común de respuesta; no es el dominio de negocio. |
| crosscutting/messages | Mensajes comunes de presentación. |
| crosscutting/persistence | Entidades JPA, repositorios y mappers de persistencia. |
| infrastructure | Arranque, configuración, excepciones HTTP, mensajería técnica y seguridad de claves en Clientes. |
| modules | Funcionalidades agrupadas por responsabilidad: API/consumer, casos de uso, puertos y adaptadores. |

Gestor Clientes contiene el módulo `clientes`; Gestor Cuentas contiene `cuentas`, `movimientos`, `reportes` y `clientes` (referencia local y consumo de eventos). Los recursos de cada servicio incluyen `application.yml` y `db/migration/`; las pruebas se encuentran en `src/test/java`.

Más detalle: [Arquitectura](docs/arquitectura.md).

## Bases de datos

Se utiliza Database per Service. Los dos contenedores PostgreSQL mantienen volúmenes independientes; dentro de Docker se conectan por el nombre del servicio y el puerto 5432.

### gestor_clientes

| Tabla | Descripción |
| --- | --- |
| persona | Datos personales, identificación única y versión del agregado. |
| cliente | Código de cliente único, hash de contraseña y estado. Comparte PK con persona mediante herencia JPA JOINED. |
| outbox | Eventos pendientes o publicados, intentos y próxima fecha de envío. |

```mermaid
erDiagram
    PERSONA ||--|| CLIENTE : herencia
    PERSONA {
        bigint id PK
        varchar identificacion UK
        bigint version
    }
    CLIENTE {
        bigint id PK,FK
        varchar cliente_id UK
        varchar clave_hash
        boolean estado
    }
    OUTBOX {
        uuid event_id PK
        varchar event_type
        bigint aggregate_version
        bigint cliente_pk
        timestamptz publicado_en
    }
```

### gestor_cuentas

| Tabla | Descripción |
| --- | --- |
| cliente_referencia | Proyección local de id, código, nombre, estado y versión del cliente. |
| cuenta | Número único, titular local, tipo, saldo inicial, saldo disponible y estado. |
| movimiento | Fecha, valor, tipo, saldo resultante, clase, referencia de corrección y clave de operación. |
| inbox | Identificadores únicos de eventos consumidos para evitar reprocesos. |

```mermaid
erDiagram
    CLIENTE_REFERENCIA ||--o{ CUENTA : titular
    CUENTA ||--o{ MOVIMIENTO : registra
    MOVIMIENTO o|--o{ MOVIMIENTO : origen
    CLIENTE_REFERENCIA {
        bigint id PK
        varchar cliente_id UK
        bigint version
    }
    CUENTA {
        bigint id PK
        bigint cliente_id FK
        varchar numero_cuenta UK
        numeric saldo_inicial
        numeric saldo_disponible
    }
    MOVIMIENTO {
        bigint id PK
        bigint cuenta_id FK
        timestamptz fecha
        numeric valor
        numeric saldo
        varchar clase_movimiento
        bigint movimiento_origen_id FK
        varchar operacion_id
    }
    INBOX {
        uuid event_id PK
        timestamptz procesado_en
    }
```

No existe una clave foránea entre las dos bases. Los identificadores de la proyección local llegan por eventos. Los importes usan `BigDecimal` y `NUMERIC(19,2)`; los números de cuenta y teléfonos son texto para conservar ceros iniciales. Las restricciones de unicidad, claves foráneas, saldos no negativos e índices complementan las reglas de dominio.

### Migraciones y consultas

Flyway aplica las migraciones versionadas al arrancar. Hibernate valida el esquema con `ddl-auto: validate`.

| Servicio | Migraciones |
| --- | --- |
| Clientes | V1__crear_clientes.sql, V2__crear_outbox.sql |
| Cuentas | V1__crear_cuentas.sql, V2__crear_inbox.sql, V3__control_movimientos.sql |

El archivo [database/BaseDatos.sql](database/BaseDatos.sql) contiene el esquema consolidado de ambas bases, seleccionando el bloque por el nombre de la base mediante psql. Se entrega como referencia y para uso sobre bases vacías independientes. No debe ejecutarse adicionalmente en el entorno que ya administra Flyway.

Para consultar las tablas del entorno local con las credenciales predeterminadas:

```bash
docker compose exec postgres-clientes psql -U gestor -d gestor_clientes -c '\dt'
docker compose exec postgres-cuentas psql -U gestor -d gestor_cuentas -c '\dt'
docker compose exec postgres-cuentas psql -U gestor -d gestor_cuentas -c "SELECT numero_cuenta, saldo_inicial, saldo_disponible FROM cuenta;"
```

Si se configuró otro usuario, reemplazar `gestor`. Los datos de los ejemplos se crean mediante Postman o la API; las migraciones no precargan clientes de prueba.

Más detalle: [Modelo de datos](docs/modelo-datos.md).

## Comunicación entre microservicios

Gestor Clientes publica eventos de creación, actualización e inactivación. Gestor Cuentas consume esos eventos y actualiza su referencia local sin consultar la API de Clientes.

```mermaid
flowchart LR
    S[ClienteService] --> TX[Cliente y Outbox: misma transacción]
    TX --> P[OutboxPublisher]
    P --> EX[clientes.events]
    EX --> Q[cuentas.clientes.queue]
    Q --> C[ClienteConsumer]
    C --> IT[Inbox y referencia: misma transacción]
    Q -. tras reintentos .-> DLQ[cuentas.clientes.dlq]
```

| Elemento | Configuración |
| --- | --- |
| Exchange | clientes.events (topic, durable) |
| Cola | cuentas.clientes.queue |
| Routing keys | cliente.creado, cliente.actualizado, cliente.eliminado |
| Exchange de errores | clientes.events.dlx |
| Cola de errores | cuentas.clientes.dlq |

Outbox almacena el evento junto al cambio del cliente; el publicador verifica la confirmación de RabbitMQ y reintenta los fallos. Inbox evita aplicar dos veces el mismo eventId y el control de versión impide que un evento antiguo sobrescriba uno nuevo. La entrega es al menos una vez, no exactamente una vez.

La consistencia entre servicios es eventual. Si se intenta crear una cuenta antes de que llegue la referencia del cliente, se devuelve HTTP 409 con `CLIENTE_NO_SINCRONIZADO`; se puede reintentar una vez sincronizado. La creación y reactivación de cuentas requieren un cliente activo. La inactivación de un cliente no borra ni inactiva automáticamente sus cuentas existentes.

Más detalle: [Comunicación asincrónica](docs/comunicacion-asincronica.md).

## API REST

Los contratos completos se pueden consultar en Swagger UI. La API usa JSON, respuestas exitosas con `ApiResponse` y errores con `ProblemDetail` (application/problem+json).

| Servicio | Método | Ruta |
| --- | --- | --- |
| Clientes :8081 | POST | /api/clientes |
| Clientes :8081 | GET | /api/clientes?page=0&size=20 |
| Clientes :8081 | GET, PUT, PATCH, DELETE | /api/clientes/{clienteId} |
| Cuentas :8082 | POST | /api/cuentas |
| Cuentas :8082 | GET | /api/cuentas?clienteId=CLI-001&page=0&size=20 |
| Cuentas :8082 | GET, PUT, PATCH | /api/cuentas/{numeroCuenta} |
| Cuentas :8082 | POST | /api/movimientos |
| Cuentas :8082 | GET | /api/movimientos?numeroCuenta=478758&page=0&size=20 |
| Cuentas :8082 | GET, PUT, PATCH | /api/movimientos/{id} |
| Cuentas :8082 | GET | /api/reportes?fecha=2022-02-08,2022-02-10&cliente=CLI-002 |

DELETE de clientes realiza una inactivación lógica. No se implementa DELETE de cuentas o movimientos porque su alcance es CRU y se conserva el historial. Las consultas paginadas comienzan en cero y permiten hasta 100 registros por página.

### Ejemplo de flujo

Ejecutar las siguientes solicitudes desde Swagger o Postman sobre una base nueva. Las fechas y valores son ejemplos de la prueba, no credenciales reales.

**1. Crear un cliente** — POST http://localhost:8081/api/clientes

```json
{
  "clienteId": "CLI-001",
  "nombre": "Jose Lema",
  "genero": "MASCULINO",
  "edad": 30,
  "identificacion": "1234567890",
  "direccion": "Otavalo sn y principal",
  "telefono": "098254785",
  "contrasena": "1234",
  "estado": true
}
```

**2. Crear una cuenta** — POST http://localhost:8082/api/cuentas

Una vez sincronizado el cliente mediante RabbitMQ:

```json
{
  "numeroCuenta": "478758",
  "clienteId": "CLI-001",
  "tipoCuenta": "AHORROS",
  "saldoInicial": 2000,
  "estado": true
}
```

**3. Registrar un retiro** — POST http://localhost:8082/api/movimientos

Enviar opcionalmente el encabezado `Idempotency-Key: retiro-001` para poder repetir la misma solicitud sin duplicar el movimiento.

```json
{
  "numeroCuenta": "478758",
  "tipoMovimiento": "RETIRO",
  "valor": -575,
  "fecha": "2022-02-10T12:00:00Z"
}
```

El saldo resultante es 1425. Si se repite la misma clave con los mismos datos, se devuelve el resultado original. Si se intenta retirar más de 1425 con una clave nueva, la operación se rechaza con HTTP 422 y el mensaje exacto:

```json
{
  "type": "about:blank",
  "title": "Unprocessable Entity",
  "status": 422,
  "detail": "Saldo no disponible",
  "instance": "/api/movimientos",
  "code": "SALDO_NO_DISPONIBLE"
}
```

**4. Consultar el estado de cuenta**

```http
GET http://localhost:8082/api/reportes?fecha=2022-02-08,2022-02-10&cliente=CLI-001
```

El reporte devuelve el cliente y sus cuentas, agrupando los movimientos por cuenta. Distingue el saldo inicial, saldo de apertura y cierre del período y saldo actual. Incluye cuentas sin movimientos e inactivas. El rango es inclusivo y utiliza la zona America/Bogota.

### Casos de referencia de la prueba

La colección Postman reproduce los clientes Jose Lema, Marianela Montalvo y Juan Osorio, crea cinco cuentas y valida los siguientes resultados antes de ejecutar sus escenarios adicionales de actualización y corrección:

| Cliente | Cuenta | Tipo | Saldo inicial | Movimiento | Saldo resultante |
| --- | --- | --- | ---: | ---: | ---: |
| Jose Lema | 478758 | AHORROS | 2000 | -575 | 1425 |
| Marianela Montalvo | 225487 | CORRIENTE | 100 | +600 | 700 |
| Juan Osorio | 495878 | AHORROS | 0 | +150 | 150 |
| Marianela Montalvo | 496825 | AHORROS | 540 | -540 | 0 |
| Jose Lema | 585545 | CORRIENTE | 1000 | Sin movimiento | 1000 |

Contratos detallados: [Clientes](docs/clientes.md), [Cuentas](docs/cuentas.md), [Movimientos](docs/movimientos.md), [Reportes](docs/reportes.md) y [Respuestas y errores](docs/contratos-rest.md).

## Pruebas

### Pruebas funcionales con Postman

1. Levantar Docker y comprobar ambos endpoints de salud.
2. Importar [GestorBancario.postman_collection.json](postman/GestorBancario.postman_collection.json) y [GestorBancario.local.postman_environment.json](postman/GestorBancario.local.postman_environment.json).
3. Seleccionar el ambiente local y ejecutar la colección completa, en orden, con Collection Runner y retraso de 1000 ms.

La colección usa identificadores fijos y parte de bases vacías. Espera la sincronización del cliente antes de crear sus cuentas. No debe ejecutarse sobre datos de trabajo.

También se puede ejecutar con Node.js y Newman:

```bash
npx --yes newman@6.2.1 run postman/GestorBancario.postman_collection.json -e postman/GestorBancario.local.postman_environment.json --delay-request 1000 --bail
```

Consultar [Instrucciones Postman](postman/README.md).

### Pruebas Java

Con JDK 21 y Maven 3.9 instalados, desde el directorio raíz:

```bash
# Pruebas unitarias y de arquitectura
mvn clean test

# Pruebas completas, incluyendo integración (Docker debe estar activo)
mvn clean verify
```

Surefire ejecuta las pruebas unitarias y de arquitectura; Failsafe ejecuta las pruebas de integración con PostgreSQL y RabbitMQ reales mediante Testcontainers. JaCoCo genera los informes de cobertura.

### Resultados verificados

Última publicación validada: 14 de diciembre de 2026, commit de aplicación `1eaf1496b76bd6aa7abf8ef0d18c6b20a5d68b2d`.

| Microservicio | Unitarias y arquitectura | Integración | Total |
| --- | ---: | ---: | ---: |
| Gestor Clientes | 46 | 8 | 54 |
| Gestor Cuentas | 88 | 21 | 109 |
| Total | 134 | 29 | 163 |

- Maven: 163 pruebas aprobadas, 0 fallos, 0 errores y 0 omitidas.
- Postman/Newman: 36 solicitudes y 75 comprobaciones, sin fallos.
- Docker: cinco contenedores iniciados; salud y contratos OpenAPI comprobados.
- Mensajería: sincronización de actualización e inactivación y verificación de eventos pendientes.
- GHCR: dos imágenes publicadas después de las validaciones.
- ZIP de entrega: generado y comprobado.

[Ejecución de publicación y logs](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982) · [Artefacto de pruebas y entrega](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982/artifacts/16750073393) (retención de 14 días, hasta el 28 de diciembre de 2026).

## Integración continua

El flujo de desarrollo utiliza pull requests y cuatro ramas permanentes:

```text
feature/*, fix/*, hotfix/* → develop → test → staging → main
```

| Rama de destino | Validaciones |
| --- | --- |
| develop | Compilación, pruebas unitarias, arquitectura y estructura de entregables. |
| test | Lo anterior y pruebas de integración. |
| staging | Lo anterior y entorno Docker, salud, OpenAPI, Postman y mensajería. |
| main | Validación completa y artefactos de entrega. |

Después de integrar un PR de staging a main, GitHub Actions vuelve a validar el commit integrado y publica las imágenes en:

- `ghcr.io/mangelmorenomoreno/gestor-bancario-clientes`
- `ghcr.io/mangelmorenomoreno/gestor-bancario-cuentas`

Los tags son `latest` y `sha-<commit completo>`. Los cambios exclusivamente documentales pueden actualizarse en main sin recompilar ni publicar imágenes; por ello la revisión de documentación puede ser posterior al commit de aplicación validado.

No hay servidores permanentes asociados a los ambientes. El entorno de CI es temporal y se elimina al finalizar. No se requiere VPS.

Más detalle: [Integración continua](docs/integracion-continua.md).

## Decisiones y límites

| Aspecto | Solución implementada |
| --- | --- |
| Integridad monetaria | BigDecimal, transacciones locales, restricciones SQL, bloqueo de cuenta y conservación del historial. |
| Rendimiento | Paginación de listados, índices por cliente y cuenta/fecha, consultas conjuntas de reportes. |
| Resiliencia | Outbox/Inbox, confirmaciones, reintentos, control de versión y DLQ. |
| Escalabilidad | Servicios independientes y sin sesiones locales; persistencia separada. No se han realizado pruebas de carga. |
| Protección de datos | Validación de entradas, BCrypt, exclusión de contraseñas y hashes de respuestas/eventos y puertos locales. |

La aplicación es una solución de prueba técnica, no una plataforma bancaria lista para producción. No incluye autenticación ni autorización de API, alta disponibilidad de infraestructura, reprocesamiento automatizado de DLQ ni limpieza periódica de Outbox/Inbox. El reporte no reconstruye el estado histórico del titular o cuenta (usa sus datos actuales) y no está paginado. La infraestructura de producción requeriría controles adicionales.

## Entregables

| Entregable | Ubicación |
| --- | --- |
| Código fuente | [Repositorio público](https://github.com/mangelmorenomoreno/gestor-bancario) |
| ZIP actualizado | [Descargar rama main](https://github.com/mangelmorenomoreno/gestor-bancario/archive/refs/heads/main.zip) |
| Script de base de datos | [BaseDatos.sql](database/BaseDatos.sql) |
| Colección Postman | [Colección](postman/GestorBancario.postman_collection.json) y [ambiente](postman/GestorBancario.local.postman_environment.json) |
| Ejecución Docker | [docker-compose.yml](docker-compose.yml) |
| Evidencias | [GitHub Actions](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982) |
| Documentación técnica | [docs/](docs/) y este README |

Se utiliza Postman en lugar de Karate DSL. Los entregables técnicos están disponibles en el repositorio; el envío del ZIP y de la URL en la plataforma de evaluación corresponde al proceso externo de entrega.

