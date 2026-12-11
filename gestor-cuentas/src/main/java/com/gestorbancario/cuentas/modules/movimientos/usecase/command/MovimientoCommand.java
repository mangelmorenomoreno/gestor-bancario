package com.gestorbancario.cuentas.modules.movimientos.usecase.command;

import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;

import java.math.BigDecimal;
import java.time.Instant;

public record MovimientoCommand(String numeroCuenta, TipoMovimiento tipoMovimiento,
                                BigDecimal valor, Instant fecha, String operacionId) {
}
