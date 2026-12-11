# Base de datos

Cada microservicio administra su propia base PostgreSQL. Las migraciones Flyway en `src/main/resources/db/migration` son la fuente del esquema utilizado por la aplicación.

El archivo [BaseDatos.sql](BaseDatos.sql) contiene el esquema de ambas bases, incluidas las migraciones V2 de Outbox e Inbox y V3 de control de movimientos y cumple con el nombre solicitado en la prueba.

## Ejecución habitual

Iniciar con Docker Compose según el README principal. Flyway crea las tablas y Hibernate valida el esquema. No ejecutar el script manual antes de iniciar las aplicaciones.

## Consulta o ejecución manual del esquema

El archivo utiliza psql y selecciona el bloque SQL según el nombre de la base. Se puede probar sobre dos bases vacías, independientes de las usadas por Flyway:

```bash
psql -h localhost -p 5433 -U gestor -d gestor_clientes -f database/BaseDatos.sql
psql -h localhost -p 5434 -U gestor -d gestor_cuentas -f database/BaseDatos.sql
```

Estas instrucciones son para una validación manual sobre bases nuevas, no para inicializar un ambiente administrado por Flyway. Los puertos son los del entorno local; no ejecutar en bases ya migradas. No se incluyen datos personales reales ni credenciales de producción.

El script se actualizará al incorporar las siguientes migraciones.
