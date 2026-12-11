package com.gestorbancario.cuentas.modules.cuentas.usecase.command;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;

import java.math.BigDecimal;

public record CuentaCommand(String numeroCuenta, String clienteId, TipoCuenta tipoCuenta,
                            BigDecimal saldoInicial, Boolean estado) {
}
