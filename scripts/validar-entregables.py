from pathlib import Path
import json
import re


raiz = Path(__file__).resolve().parent.parent

coleccion = json.loads((raiz / "postman/GestorBancario.postman_collection.json").read_text(encoding="utf-8"))
ambiente = json.loads((raiz / "postman/GestorBancario.local.postman_environment.json").read_text(encoding="utf-8"))

assert coleccion["info"]["schema"].endswith("/v2.1.0/collection.json")
assert {v["key"] for v in ambiente["values"]} == {"clientesUrl", "cuentasUrl"}

solicitudes = [item for carpeta in coleccion["item"] for item in carpeta["item"]]

for solicitud in solicitudes:
    peticion = solicitud["request"]
    assert re.match(r"^\{\{(clientesUrl|cuentasUrl)\}\}/api/", peticion["url"]), solicitud["name"]
    assert any(evento["listen"] == "test" for evento in solicitud["event"]), solicitud["name"]
    if "body" in peticion:
        json.loads(peticion["body"]["raw"])

for ruta in ("clientes", "cuentas", "movimientos", "reportes"):
    assert any("/api/" + ruta in s["request"]["url"] for s in solicitudes), ruta

sql = (raiz / "database/BaseDatos.sql").read_text(encoding="utf-8")
bloques = {
    "clientes": sql.split("\\if :es_clientes", 1)[1].split("\\elif :es_cuentas", 1)[0],
    "cuentas": sql.split("\\elif :es_cuentas", 1)[1].split("\\else", 1)[0],
}

for servicio, bloque in bloques.items():
    migraciones = sorted((raiz / f"gestor-{servicio}/src/main/resources/db/migration").glob("V*.sql"))

    assert migraciones, f"No hay migraciones de {servicio}"

    contenido = "\n\n".join(archivo.read_text(encoding="utf-8").strip() for archivo in migraciones)
    esquema = bloque.strip().removeprefix("BEGIN;").removesuffix("COMMIT;").strip()

    assert re.sub(r"\s+", " ", contenido) == re.sub(r"\s+", " ", esquema), (
        f"BaseDatos.sql no coincide con las migraciones de {servicio}"
    )

print(f"Entregables válidos: {len(solicitudes)} solicitudes Postman y migraciones sincronizadas.")
