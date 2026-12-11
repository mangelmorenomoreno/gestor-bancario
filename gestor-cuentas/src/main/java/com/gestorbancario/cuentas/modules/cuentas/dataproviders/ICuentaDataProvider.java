package com.gestorbancario.cuentas.modules.cuentas.dataproviders;

import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.CuentaDetalle;

import java.util.List;
import java.util.Optional;

public interface ICuentaDataProvider {

    CuentaDetalle save(Cuenta cuenta);

    Optional<CuentaDetalle> findByNumeroCuenta(String numeroCuenta);

    Optional<CuentaDetalle> findByNumeroCuentaForUpdate(String numeroCuenta);

    Optional<CuentaDetalle> findByIdForUpdate(Long id);

    boolean existsByNumeroCuenta(String numeroCuenta);

    List<CuentaDetalle> findAll(String clienteId, int page, int size);

}
