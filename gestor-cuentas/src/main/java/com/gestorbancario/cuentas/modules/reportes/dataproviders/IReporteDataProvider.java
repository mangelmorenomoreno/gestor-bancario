package com.gestorbancario.cuentas.modules.reportes.dataproviders;

import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.Movimiento;

import java.time.Instant;
import java.util.List;

public interface IReporteDataProvider {

    List<Cuenta> findCuentas(Long clienteId);

    List<Movimiento> findSaldosAnteriores(Long clienteId, Instant inicio);

    List<Movimiento> findMovimientos(Long clienteId, Instant inicio, Instant fin);

}
