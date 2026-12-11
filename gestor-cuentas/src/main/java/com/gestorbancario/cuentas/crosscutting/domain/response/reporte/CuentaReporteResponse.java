package com.gestorbancario.cuentas.crosscutting.domain.response.reporte;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;

import java.math.BigDecimal;
import java.util.List;

public record CuentaReporteResponse(String numeroCuenta, TipoCuenta tipoCuenta, boolean estado,
                                    BigDecimal saldoInicial, BigDecimal saldoInicioPeriodo,
                                    BigDecimal saldoFinPeriodo, BigDecimal saldoDisponible,
                                    List<MovimientoReporteResponse> movimientos) {
}
