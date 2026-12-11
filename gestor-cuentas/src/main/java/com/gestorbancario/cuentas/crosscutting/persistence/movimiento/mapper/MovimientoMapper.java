package com.gestorbancario.cuentas.crosscutting.persistence.movimiento.mapper;

import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.entity.CuentaEntity;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.entity.MovimientoEntity;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import org.springframework.stereotype.Component;

@Component
public class MovimientoMapper {

    public Movimiento toDomain(MovimientoEntity entity) {

        return new Movimiento(entity.getId(), entity.getCuenta().getId(),
                entity.getFecha(), entity.getTipoMovimiento(), entity.getValor(), entity.getSaldo());

    }

    public MovimientoEntity toEntity(Movimiento movimiento, CuentaEntity cuenta) {

        if (!movimiento.getCuentaId().equals(cuenta.getId())) {
            throw new IllegalArgumentException("La cuenta no corresponde al movimiento");
        }

        return new MovimientoEntity(cuenta, movimiento.getFecha(), movimiento.getTipoMovimiento(),
                movimiento.getValor(), movimiento.getSaldo());

    }

}
