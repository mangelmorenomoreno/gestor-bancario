package com.gestorbancario.cuentas.modules.cuentas.usecase;

import com.gestorbancario.cuentas.domain.model.CuentaDetalle;
import com.gestorbancario.cuentas.modules.cuentas.usecase.command.CuentaCommand;

import java.util.List;

public interface ICuentaService {

    CuentaDetalle create(CuentaCommand command);

    CuentaDetalle findByNumeroCuenta(String numeroCuenta);

    List<CuentaDetalle> findAll(String clienteId, int page, int size);

    CuentaDetalle update(String numeroCuenta, CuentaCommand command);

    CuentaDetalle patch(String numeroCuenta, CuentaCommand command);

}
