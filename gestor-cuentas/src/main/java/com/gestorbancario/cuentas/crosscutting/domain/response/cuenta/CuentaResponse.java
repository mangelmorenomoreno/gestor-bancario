package com.gestorbancario.cuentas.crosscutting.domain.response.cuenta;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;

import java.math.BigDecimal;

public record CuentaResponse(Long id, String numeroCuenta, String clienteId, String cliente,
                             TipoCuenta tipoCuenta, BigDecimal saldoInicial,
                             BigDecimal saldoDisponible, boolean estado) {
}
