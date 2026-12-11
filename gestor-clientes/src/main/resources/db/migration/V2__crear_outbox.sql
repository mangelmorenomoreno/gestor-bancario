CREATE TABLE outbox (
    event_id UUID PRIMARY KEY,
    event_type VARCHAR(30) NOT NULL,
    schema_version INTEGER NOT NULL,
    aggregate_version BIGINT NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    cliente_pk BIGINT NOT NULL,
    cliente_id VARCHAR(40) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    estado BOOLEAN NOT NULL,
    intentos INTEGER NOT NULL DEFAULT 0,
    proximo_intento TIMESTAMP WITH TIME ZONE NOT NULL,
    publicado_en TIMESTAMP WITH TIME ZONE,

    CONSTRAINT ck_outbox_version CHECK (schema_version = 1 AND aggregate_version >= 0),
    CONSTRAINT ck_outbox_intentos CHECK (intentos >= 0),
    CONSTRAINT ck_outbox_tipo CHECK (event_type IN ('cliente.creado', 'cliente.actualizado', 'cliente.eliminado'))
);

CREATE INDEX idx_outbox_pendiente ON outbox (proximo_intento, occurred_at, event_id)
WHERE publicado_en IS NULL;

INSERT INTO outbox (event_id, event_type, schema_version, aggregate_version,
                    occurred_at, cliente_pk, cliente_id, nombre, estado, proximo_intento)
SELECT gen_random_uuid(), 'cliente.creado', 1, p.version,
       CURRENT_TIMESTAMP, c.id, c.cliente_id, p.nombre, c.estado, CURRENT_TIMESTAMP
FROM cliente c
JOIN persona p ON p.id = c.id;
