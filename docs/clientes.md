# Gestión de clientes

## Endpoints

Base URL local: `http://localhost:8081/api/clientes`.

| Método | Ruta | Resultado |
| --- | --- | --- |
| POST | /api/clientes | Crea un cliente. HTTP 201 y encabezado Location. |
| GET | /api/clientes?page=0&size=20 | Lista clientes ordenados por id, con paginación. HTTP 200. |
| GET | /api/clientes/{clienteId} | Consulta un cliente por su identificador de negocio. HTTP 200. |
| PUT | /api/clientes/{clienteId} | Actualiza los datos completos. HTTP 200. |
| PATCH | /api/clientes/{clienteId} | Actualiza los campos enviados. HTTP 200. |
| DELETE | /api/clientes/{clienteId} | Inactiva el cliente sin eliminar sus datos. HTTP 200. |

La paginación comienza en cero y admite entre 1 y 100 registros por página. La respuesta contiene una lista y no incluye el total de registros. Un resultado vacío indica que no hay más datos.

## Creación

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

El ejemplo utiliza los datos del enunciado y datos adicionales ficticios para los campos que no están especificados. El clienteId es opcional al crear; si no se envía, el servicio genera un UUID. Cuando se proporciona, admite letras, números, guion y guion bajo, con máximo 40 caracteres.

Nombre, género, edad, identificación, dirección, teléfono, contraseña y estado son obligatorios en la creación. Los códigos de género son MASCULINO, FEMENINO, OTRO y NO_ESPECIFICADO. La edad no puede ser negativa. La identificación y el código del cliente son únicos.

La contraseña se recibe por separado y se protege mediante BCrypt antes de persistir. No forma parte de ClienteResponse.

## Actualización

PUT requiere todos los datos de la persona y el estado; la contraseña es opcional y, si se omite o es null, conserva el hash anterior. El clienteId no puede cambiarse.

PATCH permite modificar campos concretos. Los campos omitidos o null se conservan. Ejemplo:

```json
{
    "direccion": "Nueva dirección",
    "telefono": "098111111"
}
```

Para cambiar la contraseña:

```json
{
    "contrasena": "5678"
}
```

## Eliminación lógica

DELETE cambia el estado del cliente a false y es idempotente para un cliente existente. GET y el listado siguen mostrando los clientes inactivos para conservar la referencia histórica. PUT o PATCH pueden reactivar el cliente mediante estado true. Las cuentas no se eliminan en cascada.

Los cambios de clientes generan eventos mediante Outbox y sincronizan su referencia local en Gestor Cuentas de forma eventual. El módulo de cuentas valida que el cliente local esté activo al crear o reactivar una cuenta.

## Errores

| Código HTTP | Código funcional |
| --- | --- |
| 400 | ERROR_VALIDACION o SOLICITUD_INVALIDA |
| 404 | CLIENTE_NO_ENCONTRADO |
| 409 | CLIENTE_DUPLICADO, IDENTIFICACION_DUPLICADA o CONFLICTO |

Las restricciones únicas de PostgreSQL protegen también frente a creaciones simultáneas. Las modificaciones se realizan en transacciones de aplicación y la consulta de actualización utiliza bloqueo pesimista.

## Pruebas

ClienteServiceTest valida las reglas del servicio con proveedores simulados. ClienteControllerTest valida el contrato REST con MockMvc. ClienteApiIT verifica el ciclo de vida completo con PostgreSQL y RabbitMQ en Testcontainers y el hash almacenado. La validación completa de la versión de aplicación del 14 de diciembre de 2026 finalizó correctamente: [GitHub Actions](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982).
