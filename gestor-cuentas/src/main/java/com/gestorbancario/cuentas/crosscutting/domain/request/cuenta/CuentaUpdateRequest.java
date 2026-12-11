package com.gestorbancario.cuentas.crosscutting.domain.request.cuenta;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record CuentaUpdateRequest(

        @Pattern(regexp = "[0-9]{1,30}")
        String numeroCuenta,

        @Pattern(regexp = "[a-zA-Z0-9_-]{1,40}")
        String clienteId,

        TipoCuenta tipoCuenta,

        @DecimalMin("0")
        @Digits(integer = 17, fraction = 2)
        BigDecimal saldoInicial,

        Boolean estado

) {
}
