package com.gestorbancario.cuentas.crosscutting.domain.response.movimiento;

import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;

import java.math.BigDecimal;
import java.time.Instant;

public record MovimientoResponse(Long id, String numeroCuenta, Instant fecha,
                                 TipoMovimiento tipoMovimiento, BigDecimal valor, BigDecimal saldo,
                                 ClaseMovimiento claseMovimiento, Long movimientoOrigenId,
                                 String operacionId) {
}
