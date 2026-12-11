package com.gestorbancario.cuentas.domain.model;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.exception.CuentaInactivaException;
import com.gestorbancario.cuentas.domain.exception.MovimientoInvalidoException;
import com.gestorbancario.cuentas.domain.exception.SaldoNoDisponibleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CuentaTest {

    private static final Instant FECHA = Instant.parse("2022-02-10T12:00:00Z");

    @Test
    void debeCrearCuentaConSaldoDisponibleIgualAlInicial() {

        Cuenta cuenta = Cuenta.crear(1L, "001234", TipoCuenta.AHORROS, importe("2000"), true);

        assertThat(cuenta.getNumeroCuenta()).isEqualTo("001234");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("2000.00");

    }

    @ParameterizedTest
    @CsvSource({
            "2000, -575, 1425",
            "100, 600, 700",
            "0, 150, 150",
            "540, -540, 0"
    })
    void debeActualizarSaldoSegunMovimiento(String inicial, String valor, String saldo) {

        Cuenta cuenta = crearCuenta(inicial, true);

        Movimiento movimiento = cuenta.registrarMovimiento(importe(valor), FECHA);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo(saldo);
        assertThat(cuenta.getSaldoInicial()).isEqualByComparingTo(inicial);
        assertThat(movimiento.getSaldo()).isEqualByComparingTo(saldo);
        assertThat(movimiento.getValor()).isEqualByComparingTo(valor);
        assertThat(movimiento.getFecha()).isEqualTo(FECHA);
        assertThat(movimiento.getTipoMovimiento()).isEqualTo(
                importe(valor).signum() > 0 ? TipoMovimiento.DEPOSITO : TipoMovimiento.RETIRO
        );

    }

    @Test
    void noDebeCambiarSaldoCuandoEsInsuficiente() {

        Cuenta cuenta = crearCuenta("100", true);

        assertThatThrownBy(() -> cuenta.registrarMovimiento(importe("-101"), FECHA))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("100");

    }

    @Test
    void noDebeAceptarMovimientosEnCuentaInactiva() {

        Cuenta cuenta = crearCuenta("100", false);

        assertThatThrownBy(() -> cuenta.registrarMovimiento(importe("50"), FECHA))
                .isInstanceOf(CuentaInactivaException.class);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("100");

    }

    @Test
    void noDebeAceptarMovimientosEnCero() {

        Cuenta cuenta = crearCuenta("100", true);

        assertThatThrownBy(() -> cuenta.registrarMovimiento(BigDecimal.ZERO, FECHA))
                .isInstanceOf(MovimientoInvalidoException.class);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("100");

    }

    @Test
    void noDebeRedondearImportes() {

        Cuenta cuenta = crearCuenta("100", true);

        assertThatThrownBy(() -> cuenta.registrarMovimiento(importe("0.001"), FECHA))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("100");

    }

    @Test
    void noDebeAceptarSaldoInicialNegativo() {

        assertThatThrownBy(() -> Cuenta.crear(1L, "123456", TipoCuenta.AHORROS,
                importe("-1"), true))
                .isInstanceOf(IllegalArgumentException.class);

    }

    @Test
    void noDebeSuperarPrecisionDelSaldo() {

        Cuenta cuenta = crearCuenta("99999999999999999.99", true);

        assertThatThrownBy(() -> cuenta.registrarMovimiento(importe("0.01"), FECHA))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("99999999999999999.99");

    }

    private Cuenta crearCuenta(String saldo, boolean estado) {

        return new Cuenta(1L, 1L, "478758", TipoCuenta.AHORROS,
                importe(saldo), importe(saldo), estado);

    }

    private BigDecimal importe(String valor) {
        return new BigDecimal(valor);
    }

}
