package com.gestorbancario.cuentas.modules.movimientos.mapper;

import com.gestorbancario.cuentas.crosscutting.domain.request.movimiento.MovimientoRequest;
import com.gestorbancario.cuentas.crosscutting.domain.request.movimiento.MovimientoUpdateRequest;
import com.gestorbancario.cuentas.crosscutting.domain.response.movimiento.MovimientoResponse;
import com.gestorbancario.cuentas.domain.model.MovimientoDetalle;
import com.gestorbancario.cuentas.modules.movimientos.usecase.command.MovimientoCommand;
import org.springframework.stereotype.Component;

@Component
public class MovimientoApiMapper {

    public MovimientoCommand toCommand(MovimientoRequest request, String operacionId) {

        return new MovimientoCommand(request.numeroCuenta(), request.tipoMovimiento(),
                request.valor(), request.fecha(), operacionId);

    }

    public MovimientoCommand toCommand(MovimientoUpdateRequest request, String operacionId) {

        return new MovimientoCommand(request.numeroCuenta(), request.tipoMovimiento(),
                request.valor(), request.fecha(), operacionId);

    }

    public MovimientoResponse toResponse(MovimientoDetalle detalle) {

        var movimiento = detalle.movimiento();

        return new MovimientoResponse(movimiento.getId(), detalle.numeroCuenta(), movimiento.getFecha(),
                movimiento.getTipoMovimiento(), movimiento.getValor(), movimiento.getSaldo(),
                movimiento.getClaseMovimiento(), movimiento.getMovimientoOrigenId(), movimiento.getOperacionId());

    }

}
