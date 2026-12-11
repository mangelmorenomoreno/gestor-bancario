# Postman

Importar GestorBancario.postman_collection.json y GestorBancario.local.postman_environment.json en Postman. Seleccionar el ambiente local. La colección usa el formato 2.1, compatible con Postman 9.13.2.

Levantar las aplicaciones con Docker Compose desde la raíz del repositorio. Comprobar la salud de los dos servicios y ejecutar la colección completa en orden con Collection Runner, configurando un retraso de 1000 ms entre solicitudes. La carpeta de sincronización verifica que cada cliente exista en la referencia local antes de crear sus cuentas. Si el reporte devuelve 404, la ejecución de la colección vuelve a consultar hasta 30 intentos.

La colección parte de bases nuevas. No ejecutarla sobre datos de trabajo: usa números de cuenta y códigos fijos. Las cinco carpetas reproducen los ejemplos del enunciado y agregan validaciones de CRUD, saldo insuficiente, idempotencia y correcciones. La última carpeta realiza cambios adicionales después de verificar el reporte del enunciado.

Para una ejecución por línea de comandos, con Node.js y Newman:

```bash
npx --yes newman@6.2.1 run postman/GestorBancario.postman_collection.json -e postman/GestorBancario.local.postman_environment.json --delay-request 1000 --bail
```

La colección se ejecuta también en la validación temporal de Docker de staging y main. No se necesita un servidor permanente. Las contraseñas son únicamente datos de ejemplo.
