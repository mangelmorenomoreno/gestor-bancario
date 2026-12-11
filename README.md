# Gestor Bancario

Proyecto desarrollado como parte de una prueba de conocimientos técnicos en Java y Spring Boot.

El objetivo es administrar clientes, cuentas y movimientos bancarios, controlar el saldo disponible y generar estados de cuenta por cliente y rango de fechas.

## Requerimientos de la prueba de conocimiento

### Indicaciones generales

La prueba técnica/práctica tiene como objetivo demostrar conocimientos de arquitectura de microservicios y buenas prácticas de programación. Según el resultado, se podrá agendar una entrevista técnica para defender la solución planteada.

- Aplicar Clean Code, principios de Clean Architecture y patrones de diseño como Repository, según corresponda. Estos aspectos se tendrán en cuenta para la calificación.
- Manejar las entidades mediante JPA para la solución Java.
- Implementar manejo de excepciones.
- Realizar como mínimo una prueba unitaria.
- Desplegar la solución y garantizar su funcionamiento en Docker.
- Incluir en el README las instrucciones necesarias para el despliegue.

### Herramientas solicitadas

Para la posición Java se requiere Java con Spring Boot, un IDE de libre elección, una base de datos relacional y Postman v9.13.2 o Karate DSL para validar la API. El enunciado contempla también una alternativa .NET que no aplica a esta implementación.

### Microservicios

Separar la solución en dos microservicios, agrupando Persona y Cliente en uno, y Cuenta y Movimiento en el otro. Debe existir comunicación asincrónica entre ambos.

Se requiere cumplir F1, F2, F3, F4 y F5; F6 es deseable. Para obtener la máxima puntuación se espera implementar también F6 y F7. Aunque F7 aparece como consideración adicional, el despliegue funcional en Docker se exige en las indicaciones generales y en los entregables.

La solución debe contemplar rendimiento, escalabilidad y resiliencia, sin que sea obligatorio implementar todos los mecanismos asociados a estos factores.

### Modelo de entidades

| Entidad | Atributos solicitados | Restricciones |
| --- | --- | --- |
| Persona | Nombre, género, edad, identificación, dirección, teléfono | Clave primaria (PK). |
| Cliente | clienteid, contraseña, estado | Hereda de Persona y debe tener una clave única (PK). |
| Cuenta | Número de cuenta, tipo de cuenta, saldo inicial, estado | Entidad con clave única. |
| Movimiento | Fecha, tipo de movimiento, valor, saldo | Entidad con clave única. |

Las tablas de los casos de uso son una guía. Se podrán incluir campos adicionales cuando el diseño lo requiera.

### Funcionalidades de la API REST

Utilizar GET, POST, PUT, PATCH y DELETE en las operaciones donde corresponda, según el criterio de diseño.

#### F1. Gestión de clientes, cuentas y movimientos

- Cliente: CRUD (crear, leer, actualizar y eliminar).
- Cuenta: CRU (crear, leer y actualizar).
- Movimiento: CRU (crear, leer y actualizar).

Rutas solicitadas: `/clientes`, `/cuentas` y `/movimientos`. Los entregables indican el prefijo `/api`; se propone conservar estos nombres bajo dicho prefijo.

| Recurso | Métodos a contemplar | Ruta propuesta |
| --- | --- | --- |
| Clientes | POST, GET, PUT, PATCH, DELETE | `/api/clientes` |
| Cuentas | POST, GET, PUT, PATCH | `/api/cuentas` |
| Movimientos | POST, GET, PUT | `/api/movimientos` |

Las rutas de detalle utilizan el código de cliente, el número de cuenta o el identificador de movimiento. Las actualizaciones de movimientos preservan el registro original mediante reversos y correcciones.

#### F2. Registro de movimientos

- Admitir valores positivos y negativos.
- Actualizar el saldo disponible de la cuenta al registrar un movimiento.
- Mantener el registro de las transacciones realizadas.

#### F3. Saldo insuficiente

Si un movimiento no cuenta con saldo suficiente, se debe informar el mensaje exacto:

```text
Saldo no disponible
```

El mecanismo de captura y presentación del error queda a criterio del desarrollador. La solución deberá evitar que una operación rechazada altere el saldo.

#### F4. Reporte de estado de cuenta

Generar un reporte por cliente y rango de fechas, que incluya:

- Cuentas asociadas con sus respectivos saldos.
- Detalle de movimientos de las cuentas.

El endpoint solicitado es `/reportes?fecha=rango fechas&cliente`. El resultado debe retornar información en formato JSON. La forma de enviar el rango y el identificador del cliente, así como la estructura final de respuesta, quedan a criterio del desarrollador.

Ejemplo de solicitud del reporte implementado:

```http
GET /api/reportes?fecha=2022-02-08,2022-02-10&cliente=CLI-002
```

#### F5. Pruebas unitarias

Implementar al menos una prueba unitaria para la entidad de dominio Cliente.

#### F6. Pruebas de integración

Implementar al menos una prueba de integración.

#### F7. Despliegue

Desplegar la solución en contenedores y verificar que funcione correctamente.

### Casos de uso de referencia

Los siguientes datos corresponden a los ejemplos proporcionados en la prueba. Las contraseñas son valores de ejemplo para las pruebas, no credenciales de acceso a la infraestructura.

#### 1. Creación de usuarios

| Nombres | Dirección | Teléfono | Contraseña | Estado |
| --- | --- | --- | --- | --- |
| Jose Lema | Otavalo sn y principal | 098254785 | 1234 | true |
| Marianela Montalvo | Amazonas y NNUU | 097548965 | 5678 | true |
| Juan Osorio | 13 junio y Equinoccial | 098874587 | 1245 | true |

El enunciado no proporciona género, edad, identificación ni clienteid para estos ejemplos. La colección Postman utiliza los códigos CLI-001, CLI-002 y CLI-003 y datos adicionales ficticios.

#### 2. Creación de cuentas de usuario

| Número de cuenta | Tipo | Saldo inicial | Estado | Cliente |
| --- | --- | ---: | --- | --- |
| 478758 | Ahorros | 2000 | true | Jose Lema |
| 225487 | Corriente | 100 | true | Marianela Montalvo |
| 495878 | Ahorros | 0 | true | Juan Osorio |
| 496825 | Ahorros | 540 | true | Marianela Montalvo |

#### 3. Creación de una nueva cuenta corriente para Jose Lema

| Número de cuenta | Tipo | Saldo inicial | Estado | Cliente |
| --- | --- | ---: | --- | --- |
| 585545 | Corriente | 1000 | true | Jose Lema |

#### 4. Registro de movimientos

| Número de cuenta | Tipo | Saldo inicial | Estado | Movimiento | Saldo resultante calculado |
| --- | --- | ---: | --- | ---: | ---: |
| 478758 | Ahorros | 2000 | true | -575 | 1425 |
| 225487 | Corriente | 100 | true | 600 | 700 |
| 495878 | Ahorros | 0 | true | 150 | 150 |
| 496825 | Ahorros | 540 | true | -540 | 0 |

Los valores negativos representan retiros y los positivos depósitos. La última columna es un cálculo de los resultados esperados, no una evidencia de ejecución.

#### 5. Listado de movimientos por fechas y usuario

Ejemplo del estado de cuenta de Marianela Montalvo:

| Fecha | Cliente | Número de cuenta | Tipo | Saldo inicial | Estado | Movimiento | Saldo disponible |
| --- | --- | --- | --- | ---: | --- | ---: | ---: |
| 10/2/2022 | Marianela Montalvo | 225487 | Corriente | 100 | true | 600 | 700 |
| 8/2/2022 | Marianela Montalvo | 496825 | Ahorros | 540 | true | -540 | 0 |

Ejemplo JSON de referencia del enunciado (se añade la coma faltante para que sea JSON válido):

```json
{
    "Fecha": "10/2/2022",
    "Cliente": "Marianela Montalvo",
    "Numero Cuenta": "225487",
    "Tipo": "Corriente",
    "Saldo Inicial": 100,
    "Estado": true,
    "Movimiento": 600,
    "Saldo Disponible": 700
}
```

Este ejemplo ilustra los datos requeridos; no representa todavía el contrato definitivo ni una respuesta ejecutada de la API.


## Arquitectura

La solución se divide en dos microservicios independientes:

- **gestor-clientes:** administración de personas y clientes.
- **gestor-cuentas:** administración de cuentas, movimientos y reportes.

Cada servicio administra su propia base de datos PostgreSQL. La comunicación asincrónica se realiza mediante RabbitMQ, sin acceso directo a la base de datos del otro servicio.

El código se organiza por módulos funcionales mediante una arquitectura hexagonal modular. Se separa el modelo de dominio de las entidades JPA, los casos de uso de los adaptadores y los contratos REST de los proveedores de datos. Spring administra las transacciones de aplicación sin acoplar las reglas de dominio al framework.

Se implementan Transactional Outbox e Inbox, consumidores idempotentes, confirmaciones del publicador, reintentos y cola de mensajes fallidos. El contrato de eventos se describe en [Comunicación asincrónica](docs/comunicacion-asincronica.md).

La estructura y las responsabilidades de los paquetes se describen en [Arquitectura](docs/arquitectura.md). El [modelo de datos](docs/modelo-datos.md) describe las relaciones y restricciones de las bases PostgreSQL.

## Tecnologías

- Java 21
- Spring Boot 3.5.8
- Maven 3.9
- Spring Data JPA, Hibernate y Bean Validation
- PostgreSQL 16 y Flyway
- RabbitMQ
- Lombok
- Springdoc OpenAPI
- JUnit 5, Mockito, Testcontainers y ArchUnit
- Maven Surefire y Failsafe para pruebas unitarias y de integración
- Docker y Docker Compose
- GitHub Actions, GitHub Container Registry y JaCoCo

## Alcance

- [x] F1. CRUD de clientes y CRU de cuentas y movimientos.
- [x] F2. Registro de movimientos y actualización de saldos.
- [x] F3. Validación de saldo disponible.
- [x] F4. Reporte de estado de cuenta por cliente y fechas.
- [x] F5. Prueba unitaria de la entidad Cliente.
- [ ] F6. Pruebas de integración.
- [ ] F7. Validación del despliegue en contenedores.

Se cuenta con los modelos de dominio, entidades JPA, repositorios, mappers y migraciones iniciales. Se incorporaron pruebas de Cliente, Cuenta, Movimiento y persistencia. Se integraron los contratos comunes de respuesta, el manejo global de errores y el adaptador BCrypt. El módulo de clientes incorpora CRUD REST, servicios transaccionales, validación de duplicados y eliminación lógica. El módulo de mensajería sincroniza la referencia local de clientes. El módulo de cuentas incorpora creación, consulta, actualización, validación de cliente activo y preservación de saldos. El módulo de movimientos incorpora registro, consulta y corrección, con actualización atómica del saldo, idempotencia y control de concurrencia. El módulo de reportes incorpora estados de cuenta por cliente y rango de fechas, con saldos históricos y movimientos agrupados por cuenta.

Los formatos de respuesta y error se describen en [Contratos REST](docs/contratos-rest.md).

## Ejecución local

Requisitos: JDK 21 y Maven 3.9, o Docker con Docker Compose v2.

Para compilar ambos servicios y ejecutar las pruebas unitarias y de arquitectura (sin Docker):

```bash
mvn clean test
```

Para ejecutar también las pruebas de integración con PostgreSQL y RabbitMQ mediante Testcontainers, iniciar Docker y ejecutar:

```bash
mvn clean verify
```

Las pruebas de integración se ejecutan con Maven Failsafe. La construcción de imágenes utiliza la fase package, que no inicia Testcontainers.

Para validar la configuración de Docker Compose y levantar la infraestructura y las aplicaciones:

```bash
docker compose config --quiet
docker compose up --build -d
```

| Servicio | Puerto local | Estado |
| --- | --- | --- |
| gestor-clientes | 8081 | http://localhost:8081/actuator/health |
| gestor-cuentas | 8082 | http://localhost:8082/actuator/health |
| RabbitMQ | 15672 | http://localhost:15672 |
| PostgreSQL clientes | 5433 | |
| PostgreSQL cuentas | 5434 | |

Las credenciales por defecto son únicamente para desarrollo local. Se pueden sobrescribir copiando `.env.example` a `.env`.

Documentación de API: `/swagger-ui/index.html` en cada servicio. Los endpoints de clientes están disponibles bajo `/api/clientes` y los de cuentas bajo `/api/cuentas`. Los movimientos se gestionan mediante `/api/movimientos`; consultar [Movimientos bancarios](docs/movimientos.md). El reporte está disponible en `/api/reportes`; consultar [Estados de cuenta](docs/reportes.md). Consultar [Gestión de clientes](docs/clientes.md) y [Gestión de cuentas](docs/cuentas.md) para conocer los contratos y ejemplos.

Para detener los contenedores:

```bash
docker compose down
```

## Pruebas funcionales con Postman

Importar los dos archivos JSON de la carpeta postman y seleccionar el ambiente local. Ejecutar la colección completa en orden con Collection Runner y un retraso de 1000 ms. Usar bases nuevas porque las solicitudes utilizan los identificadores fijos del enunciado. La colección espera la sincronización de clientes antes de crear cuentas.

También se puede ejecutar mediante Newman con Node.js:

```bash
npx --yes newman@6.2.1 run postman/GestorBancario.postman_collection.json -e postman/GestorBancario.local.postman_environment.json --delay-request 1000 --bail
```

Consultar [instrucciones Postman](postman/README.md). Staging y main ejecutan las solicitudes sobre contenedores temporales y guardan el resultado de las pruebas.

## Control de versiones

- `develop`: integración de funcionalidades.
- `test`: validación de integración y regresión.
- `staging`: validación del entorno completo mediante Docker.
- `main`: versión estable y publicación de imágenes.
- `feature/*`, `fix/*`, `hotfix/*`: ramas de trabajo.

El flujo de promoción se realiza mediante pull requests:

```text
feature/* → develop → test → staging → main
```

Cada rama de destino tiene sus propias validaciones. La integración continua ejecuta Maven, ArchUnit, Testcontainers, JaCoCo y, según el ambiente, Docker Compose y comprobaciones de salud. Las imágenes de main se publican en GHCR únicamente después de validar el commit integrado.

Consultar [Integración continua y entornos](docs/integracion-continua.md) para revisar las reglas, evidencias y alcance de cada validación.

### Ejecución con imágenes publicadas

Una vez que exista una versión publicada y los paquetes sean públicos (o se haya iniciado sesión con permisos de lectura), se puede ejecutar el entorno sin compilar el código:

```bash
docker compose -f docker-compose.yml -f docker-compose.ghcr.yml pull
docker compose -f docker-compose.yml -f docker-compose.ghcr.yml up -d --no-build
```

El tag por defecto es `latest`. Se puede establecer `GESTOR_IMAGE_TAG=sha-<commit>` en el archivo .env para utilizar una versión específica.

Para detener este entorno se deben utilizar los mismos dos archivos Compose:

```bash
docker compose -f docker-compose.yml -f docker-compose.ghcr.yml down
```

El despliegue de validación en GitHub Actions es temporal. No se requiere un VPS ni un servidor público permanente.

## Entregables de la prueba

- [x] Script [BaseDatos.sql](database/BaseDatos.sql) con el esquema de ambas bases.
- [x] [Colección Postman](postman/GestorBancario.postman_collection.json) con 36 solicitudes y [ambiente local](postman/GestorBancario.local.postman_environment.json). Ejecución pendiente de validar en staging.
- No aplica Karate DSL: se utiliza Postman.
- [ ] Repositorio público de GitHub con todos los archivos generados y URL publicada en los comentarios del ejercicio.
- [ ] Archivo comprimido .zip o .rar con todos los archivos generados, para subirlo en la entrega.
- [ ] Solución desplegada y funcionamiento verificado en Docker.
- [x] README con las instrucciones de ejecución y despliegue.

Repositorio de la solución: https://github.com/mangelmorenomoreno/gestor-bancario

### Consideraciones de diseño propuestas

| Factor | Estrategia prevista |
| --- | --- |
| Rendimiento | Índices en consultas por cliente, cuenta y fecha; paginación donde corresponda. |
| Escalabilidad | Servicios independientes, sin estado de sesión local y con persistencia separada. |
| Resiliencia | Reintentos controlados, manejo de mensajes fallidos e idempotencia en la comunicación asincrónica. |
| Integridad | Transacciones locales, BigDecimal para importes y control de concurrencia en movimientos. |
| Seguridad | Validación de entradas, protección de contraseñas y exclusión de datos sensibles de respuestas y eventos. |

Estas estrategias son decisiones propuestas para la solución, no funcionalidades ya verificadas.

### Validación del despliegue

Una vez construidos los contenedores, comprobar su estado con:

```bash
docker compose ps
docker compose logs gestor-clientes gestor-cuentas
```

Consultar los endpoints de salud de los dos servicios indicados en la sección de ejecución local. Para revisar el entorno de mensajería, ingresar al panel de RabbitMQ con las credenciales locales configuradas en el archivo `.env` o los valores de desarrollo de `.env.example`.

La compilación Maven, las pruebas y el arranque completo en Docker se validan mediante los workflows de GitHub Actions. La estructura inicial superó las validaciones de develop. El modelo de datos superó las pruebas de develop, incluida la prueba unitaria de Cliente. Las pruebas de integración quedan pendientes de ejecutar en test. El módulo REST de clientes superó la validación de develop. La mensajería superó la validación de develop. El módulo de cuentas superó la validación de develop. Los movimientos superaron la validación de develop. El reporte superó la validación de develop. F1 a F4 están implementados y cuentan con pruebas unitarias y de contrato aprobadas; la validación integral de F6 y F7 permanece pendiente.
