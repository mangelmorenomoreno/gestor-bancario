ALTER TABLE movimiento
    ADD COLUMN clase_movimiento VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    ADD COLUMN movimiento_origen_id BIGINT,
    ADD COLUMN operacion_id VARCHAR(80);

ALTER TABLE movimiento
    ADD CONSTRAINT fk_movimiento_origen FOREIGN KEY (movimiento_origen_id) REFERENCES movimiento (id),
    ADD CONSTRAINT ck_movimiento_clase CHECK (
        (clase_movimiento = 'NORMAL' AND movimiento_origen_id IS NULL)
        OR (clase_movimiento IN ('REVERSO', 'CORRECCION') AND movimiento_origen_id IS NOT NULL)
    ),
    ADD CONSTRAINT uq_movimiento_operacion UNIQUE (cuenta_id, operacion_id),
    ADD CONSTRAINT uq_movimiento_origen_clase UNIQUE (movimiento_origen_id, clase_movimiento);
