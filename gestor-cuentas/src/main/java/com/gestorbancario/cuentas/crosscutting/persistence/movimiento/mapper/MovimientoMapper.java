package com.gestorbancario.cuentas.crosscutting.persistence.movimiento.mapper;

import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.entity.CuentaEntity;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.entity.MovimientoEntity;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.domain.model.MovimientoDetalle;
import org.springframework.stereotype.Component;

@Component
public class MovimientoMapper {

    public Movimiento toDomain(MovimientoEntity entity) {

        return new Movimiento(entity.getId(), entity.getCuenta().getId(),
                entity.getFecha(), entity.getTipoMovimiento(), entity.getValor(), entity.getSaldo(),
                entity.getClaseMovimiento(), entity.getMovimientoOrigenId(), entity.getOperacionId());

    }

    public MovimientoDetalle toDetalle(MovimientoEntity entity) {

        return new MovimientoDetalle(toDomain(entity), entity.getCuenta().getNumeroCuenta());

    }

    public MovimientoEntity toEntity(Movimiento movimiento, CuentaEntity cuenta) {

        if (!movimiento.getCuentaId().equals(cuenta.getId())) {
            throw new IllegalArgumentException("La cuenta no corresponde al movimiento");
        }

        return new MovimientoEntity(cuenta, movimiento.getFecha(), movimiento.getTipoMovimiento(),
                movimiento.getValor(), movimiento.getSaldo(), movimiento.getClaseMovimiento(),
                movimiento.getMovimientoOrigenId(), movimiento.getOperacionId());

    }

}
