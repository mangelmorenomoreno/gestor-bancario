package com.gestorbancario.cuentas.modules.cuentas.mapper;

import com.gestorbancario.cuentas.crosscutting.domain.request.cuenta.CuentaRequest;
import com.gestorbancario.cuentas.crosscutting.domain.request.cuenta.CuentaUpdateRequest;
import com.gestorbancario.cuentas.crosscutting.domain.response.cuenta.CuentaResponse;
import com.gestorbancario.cuentas.domain.model.CuentaDetalle;
import com.gestorbancario.cuentas.modules.cuentas.usecase.command.CuentaCommand;
import org.springframework.stereotype.Component;

@Component
public class CuentaApiMapper {

    public CuentaCommand toCommand(CuentaRequest request) {

        return new CuentaCommand(request.numeroCuenta(), request.clienteId(),
                request.tipoCuenta(), request.saldoInicial(), request.estado());

    }

    public CuentaCommand toCommand(CuentaUpdateRequest request) {

        return new CuentaCommand(request.numeroCuenta(), request.clienteId(),
                request.tipoCuenta(), request.saldoInicial(), request.estado());

    }

    public CuentaResponse toResponse(CuentaDetalle detalle) {

        var cuenta = detalle.cuenta();
        var cliente = detalle.cliente();

        return new CuentaResponse(cuenta.getId(), cuenta.getNumeroCuenta(), cliente.clienteId(),
                cliente.nombre(), cuenta.getTipoCuenta(), cuenta.getSaldoInicial(),
                cuenta.getSaldoDisponible(), cuenta.isEstado());

    }

}
