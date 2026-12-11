package com.gestorbancario.cuentas.domain.model;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;

import java.math.BigDecimal;
import java.util.List;

public record CuentaReporte(String numeroCuenta, TipoCuenta tipoCuenta, boolean estado,
                            BigDecimal saldoInicial, BigDecimal saldoInicioPeriodo,
                            BigDecimal saldoFinPeriodo, BigDecimal saldoDisponible,
                            List<Movimiento> movimientos) {

    public CuentaReporte {
        movimientos = List.copyOf(movimientos);
    }

}
