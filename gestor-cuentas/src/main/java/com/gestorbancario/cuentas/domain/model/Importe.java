package com.gestorbancario.cuentas.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class Importe {

    private Importe() {
    }

    static BigDecimal validar(BigDecimal valor) {

        if (valor == null) {
            throw new IllegalArgumentException("El importe es obligatorio");
        }

        BigDecimal importe;

        try {
            importe = valor.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("El importe debe tener máximo dos decimales", ex);
        }

        if (importe.precision() > 19) {
            throw new IllegalArgumentException("El importe supera el valor permitido");
        }

        return importe;

    }

    static BigDecimal saldo(BigDecimal valor) {

        BigDecimal saldo = validar(valor);

        if (saldo.signum() < 0) {
            throw new IllegalArgumentException("El saldo no puede ser negativo");
        }

        return saldo;

    }

}
