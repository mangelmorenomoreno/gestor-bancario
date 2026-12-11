package com.gestorbancario.cuentas.crosscutting.domain.response.reporte;

import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;

import java.math.BigDecimal;
import java.time.Instant;

public record MovimientoReporteResponse(Long id, Instant fecha, TipoMovimiento tipoMovimiento,
                                        BigDecimal valor, BigDecimal saldoDisponible,
                                        ClaseMovimiento claseMovimiento, Long movimientoOrigenId) {
}
