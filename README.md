# Gestor Bancario

Proyecto desarrollado como parte de una prueba de conocimientos técnicos en Java y Spring Boot.

El objetivo es administrar clientes, cuentas y movimientos bancarios, controlar el saldo disponible y generar estados de cuenta por cliente y rango de fechas.

## Arquitectura

La solución se divide en dos microservicios independientes:

- **gestor-clientes:** administración de personas y clientes.
- **gestor-cuentas:** administración de cuentas, movimientos y reportes.

Cada servicio administra su propia base de datos PostgreSQL. La comunicación asincrónica se realizará mediante RabbitMQ, sin acceso directo a la base de datos del otro servicio.

El código se organiza por módulos funcionales, con contratos de casos de uso y proveedores de datos separados de sus implementaciones.

La estructura y las responsabilidades de los paquetes se describen en [Arquitectura](docs/arquitectura.md).

## Tecnologías

- Java 21
- Spring Boot 3.5.8
- Maven 3.9
- Spring Data JPA, Hibernate y Bean Validation
- PostgreSQL 16 y Flyway
- RabbitMQ
- Lombok
- Springdoc OpenAPI
- JUnit 5, Mockito y Testcontainers
- Docker y Docker Compose

## Alcance

- [ ] F1. CRUD de clientes y CRU de cuentas y movimientos.
- [ ] F2. Registro de movimientos y actualización de saldos.
- [ ] F3. Validación de saldo disponible.
- [ ] F4. Reporte de estado de cuenta por cliente y fechas.
- [ ] F5. Prueba unitaria de la entidad Cliente.
- [ ] F6. Pruebas de integración.
- [ ] F7. Validación del despliegue en contenedores.

Actualmente se encuentra definida la estructura inicial de los servicios. Las funcionalidades de negocio y sus pruebas se incorporarán en las siguientes etapas.

## Ejecución local

Requisitos: JDK 21 y Maven 3.9, o Docker con Docker Compose v2.

Para compilar ambos servicios:

```bash
mvn clean verify
```

Para levantar la infraestructura y las aplicaciones:

```bash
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

Documentación de API: `/swagger-ui/index.html` en cada servicio. Los endpoints bancarios aún no están implementados.

Para detener los contenedores:

```bash
docker compose down
```

## Control de versiones

- `main`: versión estable.
- `develop`: integración de cambios.
- `feature/*`: desarrollo de funcionalidades específicas.

Los cambios se integran mediante pull requests después de revisar el código y las pruebas.

## Entregables

El repositorio incluirá el código de los servicios, scripts de base de datos, colección Postman, pruebas automatizadas e instrucciones de ejecución.
