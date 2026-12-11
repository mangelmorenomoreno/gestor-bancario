package com.gestorbancario.cuentas.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SaldoNoDisponibleExceptionTest {

    @Test
    void shouldExposeTheRequiredBusinessError() {

        SaldoNoDisponibleException exception = new SaldoNoDisponibleException();

        assertThat(exception.getCode()).isEqualTo("SALDO_NO_DISPONIBLE");
        assertThat(exception.getMessage()).isEqualTo("Saldo no disponible");

    }

}
