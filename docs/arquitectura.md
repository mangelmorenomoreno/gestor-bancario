# Arquitectura

## Organización

Se mantiene un repositorio Maven multimódulo para facilitar la compilación y entrega de la prueba. Cada módulo Spring Boot genera su propio ejecutable y no depende del otro módulo.

```text
gestor-bancario/
├── gestor-clientes/
├── gestor-cuentas/
├── database/
├── postman/
├── docs/
├── docker-compose.yml
└── pom.xml
```

La estructura interna de cada servicio se organiza de la siguiente forma:

```text
crosscutting/
    domain/
        common/
        request/
        response/
    messages/
    persistence/
        <entidad>/
            entity/
            mapper/
            repository/
infrastructure/
    configuration/
    exception/
    main/
modules/
    <funcionalidad>/
        api/
        dataproviders/
            jpa/
        usecase/
```

- `api`: controladores y contratos HTTP.
- `usecase`: interfaces de servicio y reglas de negocio. Las transacciones se controlan en este nivel.
- `dataproviders`: contratos para acceder a datos y servicios externos; sus implementaciones JPA delegan en repositorios y mappers.
- `crosscutting/domain`: objetos de entrada, salida y contratos comunes.
- `crosscutting/persistence`: entidades JPA, mappers y repositorios, organizados por entidad.
- `infrastructure`: configuración, manejo de excepciones y arranque de la aplicación.

Los controladores no acceden a los repositorios ni exponen directamente entidades JPA. Los casos de uso dependen de contratos, no de implementaciones de persistencia. No se crea un módulo Java compartido entre los microservicios.

Esta organización es modular y está inspirada en puertos y adaptadores; no pretende ser una implementación de arquitectura hexagonal estricta con un dominio independiente de todos los frameworks.

## Responsabilidades

| Servicio | Módulos | Base de datos |
| --- | --- | --- |
| gestor-clientes | clientes, personas | gestor_clientes |
| gestor-cuentas | cuentas, movimientos, reportes | gestor_cuentas |

## Comunicación

RabbitMQ será el medio de comunicación asincrónica. El servicio de cuentas mantendrá una referencia local de clientes mediante eventos. Se definirá el contrato de eventos, su versionamiento y el tratamiento de duplicados antes de implementar los consumidores.

## Persistencia

Flyway administrará las migraciones de cada servicio. Hibernate no generará ni modificará el esquema automáticamente. Los valores monetarios utilizarán BigDecimal y el registro de movimientos y cambios de saldo se realizará en una transacción local.

## Consideraciones

Las contraseñas no se expondrán en respuestas ni eventos. Los datos entre servicios se sincronizarán de manera eventual. Las reglas sobre corrección de movimientos, concurrencia, reintentos y reportes históricos se definirán junto con las funcionalidades y sus pruebas.

## Estado

En esta etapa se incorpora la estructura, configuración de arranque y dependencias. No se han implementado todavía los contratos REST de negocio, entidades, migraciones ni eventos.
