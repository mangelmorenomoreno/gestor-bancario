package com.gestorbancario.cuentas.modules.reportes.usecase;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IClienteReferenciaDataProvider;
import com.gestorbancario.cuentas.modules.reportes.dataproviders.IReporteDataProvider;
import com.gestorbancario.cuentas.modules.reportes.usecase.query.ReporteQuery;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ReporteServiceTest {

    private static final LocalDate INICIO = LocalDate.of(2022, 2, 8);
    private static final LocalDate FIN = LocalDate.of(2022, 2, 10);
    private static final Instant DESDE = Instant.parse("2022-02-08T05:00:00Z");
    private static final Instant HASTA = Instant.parse("2022-02-11T05:00:00Z");

    private final IClienteReferenciaDataProvider clientes = mock(IClienteReferenciaDataProvider.class);
    private final IReporteDataProvider reportes = mock(IReporteDataProvider.class);
    private final ReporteService service = new ReporteService(clientes, reportes);

    @Test
    void debeGenerarElEstadoDeCuentaDelEnunciado() {

        registrarCliente();

        when(reportes.findCuentas(2L)).thenReturn(List.of(
                cuenta(1L, "225487", TipoCuenta.CORRIENTE, "100", "700"),
                cuenta(2L, "496825", TipoCuenta.AHORROS, "540", "0")));
        when(reportes.findMovimientos(2L, DESDE, HASTA)).thenReturn(List.of(
                movimiento(1L, 1L, HASTA.minusSeconds(1), "600", "700"),
                movimiento(2L, 2L, DESDE, "-540", "0")));

        var estado = service.consultar(new ReporteQuery("CLI-002", INICIO, FIN));

        assertThat(estado.cliente()).isEqualTo("Marianela Montalvo");
        assertThat(estado.cuentas()).hasSize(2);
        assertThat(estado.cuentas().getFirst().saldoFinPeriodo()).isEqualByComparingTo("700");
        assertThat(estado.cuentas().getLast().saldoFinPeriodo()).isEqualByComparingTo("0");
        assertThat(estado.cuentas().getFirst().movimientos()).hasSize(1);
        assertThat(estado.cuentas().getLast().movimientos()).hasSize(1);

        verify(reportes).findSaldosAnteriores(2L, DESDE);
        verify(reportes).findMovimientos(2L, DESDE, HASTA);

    }

    @Test
    void debeDistinguirSaldoHistoricoYSaldoActual() {

        registrarCliente();

        when(reportes.findCuentas(2L)).thenReturn(List.of(
                cuenta(1L, "225487", TipoCuenta.CORRIENTE, "100", "900")));
        when(reportes.findSaldosAnteriores(2L, DESDE)).thenReturn(List.of(
                movimiento(1L, 1L, DESDE.minusSeconds(1), "100", "200")));
        when(reportes.findMovimientos(2L, DESDE, HASTA)).thenReturn(List.of(
                movimiento(2L, 1L, DESDE, "300", "500")));

        var cuenta = service.consultar(new ReporteQuery("CLI-002", INICIO, FIN)).cuentas().getFirst();

        assertThat(cuenta.saldoInicial()).isEqualByComparingTo("100");
        assertThat(cuenta.saldoInicioPeriodo()).isEqualByComparingTo("200");
        assertThat(cuenta.saldoFinPeriodo()).isEqualByComparingTo("500");
        assertThat(cuenta.saldoDisponible()).isEqualByComparingTo("900");

    }

    @Test
    void debeIncluirCuentasSinMovimientosEnElPeriodo() {

        registrarCliente();

        when(reportes.findCuentas(2L)).thenReturn(List.of(
                cuenta(1L, "225487", TipoCuenta.CORRIENTE, "100", "800"),
                cuenta(2L, "496825", TipoCuenta.AHORROS, "540", "540")));
        when(reportes.findSaldosAnteriores(2L, DESDE)).thenReturn(List.of(
                movimiento(1L, 1L, DESDE.minusSeconds(1), "200", "300")));

        var cuentas = service.consultar(new ReporteQuery("CLI-002", INICIO, FIN)).cuentas();

        assertThat(cuentas).hasSize(2);
        assertThat(cuentas.getFirst().saldoFinPeriodo()).isEqualByComparingTo("300");
        assertThat(cuentas.getLast().saldoFinPeriodo()).isEqualByComparingTo("540");
        assertThat(cuentas).allSatisfy(cuenta -> assertThat(cuenta.movimientos()).isEmpty());

    }

    @Test
    void debeRetornarListaVaciaParaClienteSinCuentas() {

        registrarCliente();

        assertThat(service.consultar(new ReporteQuery("CLI-002", INICIO, FIN)).cuentas()).isEmpty();

        verify(reportes, never()).findMovimientos(any(), any(), any());

    }

    @Test
    void debeConsultarClientesInactivosParaConservarHistorial() {

        when(clientes.findByClienteId("CLI-002")).thenReturn(Optional.of(
                new ClienteReferencia(2L, "CLI-002", "Marianela Montalvo", false, 1)));

        assertThat(service.consultar(new ReporteQuery("CLI-002", INICIO, FIN)).clienteId())
                .isEqualTo("CLI-002");

    }

    @Test
    void debeRechazarClienteNoEncontrado() {

        assertThatThrownBy(() -> service.consultar(new ReporteQuery("CLI-999", INICIO, FIN)))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(reportes);

    }

    @Test
    void debeRechazarRangoInvertido() {

        assertThatThrownBy(() -> service.consultar(new ReporteQuery("CLI-002", FIN, INICIO)))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(clientes, reportes);

    }

    @Test
    void debeRechazarClienteVacio() {

        assertThatThrownBy(() -> service.consultar(new ReporteQuery("", INICIO, FIN)))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(clientes, reportes);

    }

    private void registrarCliente() {

        when(clientes.findByClienteId("CLI-002")).thenReturn(Optional.of(
                new ClienteReferencia(2L, "CLI-002", "Marianela Montalvo", true, 0)));

    }

    private Cuenta cuenta(Long id, String numero, TipoCuenta tipo, String inicial, String saldo) {

        return new Cuenta(id, 2L, numero, tipo, new BigDecimal(inicial), new BigDecimal(saldo), true);

    }

    private Movimiento movimiento(Long id, Long cuentaId, Instant fecha, String valor, String saldo) {

        BigDecimal importe = new BigDecimal(valor);

        return new Movimiento(id, cuentaId, fecha,
                importe.signum() > 0 ? TipoMovimiento.DEPOSITO : TipoMovimiento.RETIRO,
                importe, new BigDecimal(saldo));

    }

}
