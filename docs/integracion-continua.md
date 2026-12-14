# Integración continua y entornos

## Flujo de promoción

Los ambientes corresponden a ramas de integración y validaciones temporales en GitHub Actions. No existen servidores permanentes asociados a estas ramas.

```mermaid
flowchart LR
    F[feature / fix / hotfix] -->|PR| D[develop]
    D -->|PR| T[test]
    T -->|PR| S[staging]
    S -->|PR| M[main]
    M -->|Validar commit integrado| R[GHCR]
```

| Destino del PR | Origen permitido | Validaciones |
| --- | --- | --- |
| develop | feature/*, fix/*, hotfix/* | Compilación, pruebas unitarias, ArchUnit, cobertura, configuración Compose y estructura de los entregables. |
| test | develop | Validaciones anteriores y pruebas de integración con Testcontainers (PostgreSQL y RabbitMQ). |
| staging | test | Validaciones anteriores, construcción de las dos imágenes, arranque de los cinco contenedores, health checks, OpenAPI, colección Postman con Newman y sincronización real de clientes. |
| main | staging | Validaciones de staging y comprobación de artefactos, ZIP del código fuente e identificación de las imágenes. |

Las promociones utilizan ramas del mismo repositorio. Los PR ejecutan el código resultante de la combinación de la rama de origen y destino, no el de una rama aislada.

Cada ambiente tiene su propio workflow de PR. La lógica de ejecución se comparte en `validacion-entorno.yml` para evitar configuraciones duplicadas. Los PR ejecutan únicamente permisos de lectura; no publican imágenes ni utilizan credenciales de producción.

No se ejecuta el pipeline en cada push a una rama de trabajo que no tenga un PR abierto. Al crear, actualizar, editar o reabrir un PR, o marcarlo como listo para revisión, se ejecutan las validaciones de la rama de destino. Un cambio posterior cancela una validación de PR que haya quedado obsoleta.

## Publicación de la versión estable

Al cerrar un PR integrado de staging hacia main, el workflow `publicacion-main.yml` vuelve a validar el commit integrado, incluyendo las pruebas, la construcción de imágenes y el arranque temporal. Solo después de superar estas comprobaciones publica las mismas imágenes validadas en GHCR.

- `ghcr.io/mangelmorenomoreno/gestor-bancario-clientes`
- `ghcr.io/mangelmorenomoreno/gestor-bancario-cuentas`

Cada imagen se etiqueta con `sha-<commit completo>` y `latest`. Se recomienda el tag del commit para reproducir una entrega determinada. Un push directo a main no activa la publicación. Los ajustes exclusivamente documentales se pueden realizar directamente en main, sin generar nuevas imágenes; el tag de aplicación conserva el commit que fue validado. El workflow no utiliza el VPS y no despliega ningún servicio permanente.

La publicación utiliza el token de GitHub Actions con permisos de escritura en Packages. La publicación de ambos paquetes está verificada en [GitHub Actions](https://github.com/mangelmorenomoreno/gestor-bancario/actions/runs/49285065982). La descarga anónima requiere que ambos paquetes sean públicos; si son privados, se necesita autenticación con permisos de lectura.

## Reintentos de Maven

El script `scripts/maven-reintentos.sh` se utiliza en las validaciones Maven de todos los ambientes y en la construcción de ambas imágenes Docker. Realiza hasta tres intentos ante errores temporales de transferencia de dependencias (HTTP 429, 502, 503, 504 o problemas de conexión reconocidos). Las esperas son de 30 y 60 segundos y los reintentos utilizan `-U` para volver a consultar el repositorio.

Los errores de compilación, las pruebas fallidas y otros errores no reconocidos conservan su resultado fallido sin reintentos. No se cambian versiones de dependencias ni se omiten verificaciones. Si se agotan los intentos, la validación falla.

## Pruebas funcionales y entrega

Todos los ambientes verifican el JSON de Postman y que BaseDatos.sql corresponda a las migraciones Flyway. Staging y main ejecutan Newman 6.2.1 sobre el entorno Docker recién creado, con las 36 solicitudes de la colección, y comprueban la propagación de la actualización e inactivación de un cliente y el envío de los eventos pendientes. Se conserva el resultado JUnit en target/ci/postman.xml.

Main genera gestor-bancario.zip con los archivos versionados del commit validado mediante git archive y comprueba su integridad. El ZIP y su SHA-256 se incluyen en el artefacto del workflow; no contienen dependencias, secretos locales ni volúmenes de base de datos.

## Evidencias

Las ejecuciones se consultan en la pestaña Actions del repositorio. Los resultados de Surefire, Failsafe y JaCoCo se guardan como artefactos durante 14 días. Staging y main conservan también el estado y los logs de Docker Compose. Main añade los hashes SHA-256 de los JAR y metadatos de las imágenes.

JaCoCo genera los informes de cobertura. No se ha establecido un umbral mínimo obligatorio.

Los contenedores y volúmenes temporales se eliminan al finalizar cada ejecución de staging o main.

## Protección de ramas

El workflow valida la ruta de promoción, pero no configura por sí mismo la protección de ramas. Para hacer obligatoria la aprobación de estas verificaciones, se deben activar las reglas de protección o rulesets de GitHub en develop, test, staging y main, exigir PR y sus comprobaciones correspondientes, y restringir pushes directos. No se han establecido aún esas reglas.
