package com.gestorbancario.cuentas.modules.movimientos.dataproviders;

import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.domain.model.MovimientoDetalle;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface IMovimientoDataProvider {

    MovimientoDetalle save(Movimiento movimiento);

    Optional<Movimiento> findById(Long id);

    Optional<MovimientoDetalle> findDetalleById(Long id);

    Optional<Movimiento> findByOperacion(Long cuentaId, String operacionId);

    Optional<Instant> findUltimaFecha(Long cuentaId);

    boolean existeReverso(Long movimientoId);

    List<MovimientoDetalle> findAll(String numeroCuenta, int page, int size);

}
