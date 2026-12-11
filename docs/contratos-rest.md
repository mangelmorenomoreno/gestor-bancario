# Contratos REST

Los controladores construyen las respuestas de la API. Los servicios y proveedores de datos trabajan con los modelos de aplicación y dominio, sin depender de HTTP.

## Respuestas exitosas

Se utiliza ApiResponse con el código funcional, mensaje, resultado y fecha UTC. Los controladores devolverán HTTP 201 al crear recursos, 200 al consultar y actualizar, y 200 al eliminar cuando se devuelva un cuerpo de confirmación. Ejemplo ilustrativo:

```json
{
    "code": "CREATED",
    "message": "Registro creado",
    "success": true,
    "data": {
        "id": 1
    },
    "timestamp": "2026-12-10T22:00:00Z"
}
```

## Errores

GlobalExceptionHandler utiliza ProblemDetail (application/problem+json). El campo code identifica el error funcional. Ejemplo para F3:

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

| HTTP | Uso |
| --- | --- |
| 400 | Solicitud inválida, JSON incorrecto, movimiento de valor cero o validación de campos. |
| 404 | Recurso no encontrado. |
| 409 | Conflicto de negocio o restricción de integridad. |
| 422 | Regla de negocio incumplida, incluyendo saldo insuficiente y cuenta inactiva. |
| 500 | Error interno no controlado, sin detalles técnicos en la respuesta. |

Las validaciones de DTO incluyen un arreglo errors con los nombres de campos inválidos. No se devuelven valores rechazados, mensajes de la base de datos, contraseñas ni trazas internas.

Los errores 405 y otros estados estándar de Spring conservan su estado y encabezados HTTP.

## Contraseñas

Gestor Clientes dispone de IClaveDataProvider y su adaptador ClaveDataProvider. Se utiliza BCrypt con el costo predeterminado de Spring Security (10). Se permite la clave de cuatro caracteres del ejemplo de la prueba; se rechazan claves vacías y las que superen 72 bytes UTF-8 para evitar truncamiento. No se recortan espacios de la clave original.

El adaptador almacena hashes, no contraseñas cifradas reversibles. No incorpora autenticación ni autorización de usuarios: estas no forman parte del alcance explícito de la prueba. El servicio de clientes utiliza el adaptador antes de persistir la clave y ClienteResponse no contiene el hash ni la contraseña.

## Validación

Los contratos se prueban mediante MockMvc usando controladores exclusivos de pruebas. No se incorporaron endpoints de prueba en producción. El adaptador BCrypt tiene pruebas unitarias de hash, verificación y validación de longitud.

Los ejemplos de este documento ilustran los contratos. El módulo de clientes está implementado; su contrato específico se describe en [Gestión de clientes](clientes.md).

## Estado de cuenta

El reporte utiliza la respuesta común ApiResponse con un modelo tipado que agrupa las cuentas y sus movimientos. Consultar [Estados de cuenta](reportes.md) para conocer los parámetros, la zona horaria y la interpretación de los saldos.
