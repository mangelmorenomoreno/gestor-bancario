package com.gestorbancario.cuentas.domain.model;

import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MovimientoTest {

    @Test
    void noDebeAceptarTipoContrarioAlValor() {

        assertThatThrownBy(() -> new Movimiento(null, 1L, Instant.EPOCH,
                TipoMovimiento.RETIRO, new BigDecimal("20"), new BigDecimal("100")))
                .isInstanceOf(IllegalArgumentException.class);

    }

    @Test
    void noDebeAceptarSaldoNegativo() {

        assertThatThrownBy(() -> Movimiento.crear(1L, Instant.EPOCH,
                new BigDecimal("-20"), new BigDecimal("-10")))
                .isInstanceOf(IllegalArgumentException.class);

    }

}
