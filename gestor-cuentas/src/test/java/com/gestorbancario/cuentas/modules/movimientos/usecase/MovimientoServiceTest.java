package com.gestorbancario.cuentas.modules.movimientos.usecase;

import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.exception.ConflictException;
import com.gestorbancario.cuentas.domain.exception.CuentaInactivaException;
import com.gestorbancario.cuentas.domain.exception.SaldoNoDisponibleException;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.CuentaDetalle;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.domain.model.MovimientoDetalle;
import com.gestorbancario.cuentas.modules.cuentas.dataproviders.ICuentaDataProvider;
import com.gestorbancario.cuentas.modules.movimientos.dataproviders.IMovimientoDataProvider;
import com.gestorbancario.cuentas.modules.movimientos.usecase.command.MovimientoCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    private static final Instant FECHA = Instant.parse("2022-02-10T12:00:00Z");

    @Mock
    private ICuentaDataProvider cuentaDataProvider;

    @Mock
    private IMovimientoDataProvider movimientoDataProvider;

    @InjectMocks
    private MovimientoService service;

    @Test
    void debeRegistrarRetiroYActualizarSaldo() {

        CuentaDetalle detalle = cuenta("2000", true);
        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758")).thenReturn(Optional.of(detalle));
        guardarMovimiento();

        Movimiento movimiento = service.create(datos("-575", "retiro-1")).movimiento();

        assertThat(movimiento.getSaldo()).isEqualByComparingTo("1425");
        assertThat(movimiento.getTipoMovimiento()).isEqualTo(TipoMovimiento.RETIRO);
        assertThat(detalle.cuenta().getSaldoDisponible()).isEqualByComparingTo("1425");

        verify(cuentaDataProvider).save(detalle.cuenta());

    }

    @Test
    void debeRegistrarDeposito() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758")).thenReturn(Optional.of(cuenta("100", true)));
        guardarMovimiento();

        Movimiento movimiento = service.create(datos("600", "deposito-1")).movimiento();

        assertThat(movimiento.getSaldo()).isEqualByComparingTo("700");
        assertThat(movimiento.getTipoMovimiento()).isEqualTo(TipoMovimiento.DEPOSITO);

    }

    @Test
    void noDebeGuardarCuandoElSaldoEsInsuficiente() {

        CuentaDetalle detalle = cuenta("100", true);
        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758")).thenReturn(Optional.of(detalle));

        assertThatThrownBy(() -> service.create(datos("-101", "retiro-2")))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");

        assertThat(detalle.cuenta().getSaldoDisponible()).isEqualByComparingTo("100");
        verify(cuentaDataProvider, never()).save(any());
        verify(movimientoDataProvider, never()).save(any());

    }

    @Test
    void noDebeRegistrarEnUnaCuentaInactiva() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758")).thenReturn(Optional.of(cuenta("100", false)));

        assertThatThrownBy(() -> service.create(datos("20", "deposito-2")))
                .isInstanceOf(CuentaInactivaException.class);

        verify(movimientoDataProvider, never()).save(any());

    }

    @Test
    void debeRetornarMovimientoExistenteAlRepetirOperacion() {

        Movimiento original = original();
        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758")).thenReturn(Optional.of(cuenta("1500", true)));
        when(movimientoDataProvider.findByOperacion(1L, "retiro-original")).thenReturn(Optional.of(original));

        Movimiento resultado = service.create(datos("-500", "retiro-original")).movimiento();

        assertThat(resultado).isSameAs(original);
        verify(cuentaDataProvider, never()).save(any());
        verify(movimientoDataProvider, never()).save(any());

    }

    @Test
    void debeRechazarClaveReutilizadaConOtroValor() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758")).thenReturn(Optional.of(cuenta("1500", true)));
        when(movimientoDataProvider.findByOperacion(1L, "retiro-original")).thenReturn(Optional.of(original()));

        assertThatThrownBy(() -> service.create(datos("-400", "retiro-original")))
                .isInstanceOf(ConflictException.class);

        verify(movimientoDataProvider, never()).save(any());

    }

    @Test
    void debeRechazarFechaAnteriorAlUltimoMovimiento() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758")).thenReturn(Optional.of(cuenta("1500", true)));
        when(movimientoDataProvider.findUltimaFecha(1L)).thenReturn(Optional.of(FECHA.plusSeconds(1)));

        assertThatThrownBy(() -> service.create(datos("100", "deposito-3")))
                .isInstanceOf(ConflictException.class);

        verify(movimientoDataProvider, never()).save(any());

    }

    @Test
    void debeCorregirMedianteReversoYNuevoMovimiento() {

        when(movimientoDataProvider.findById(10L)).thenReturn(Optional.of(original()));
        CuentaDetalle detalle = cuenta("1500", true);
        when(cuentaDataProvider.findByIdForUpdate(1L)).thenReturn(Optional.of(detalle));
        guardarMovimiento();

        Movimiento resultado = service.update(10L, datos("-300", "correccion-1")).movimiento();

        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoDataProvider, times(2)).save(captor.capture());

        Movimiento reverso = captor.getAllValues().getFirst();

        assertThat(reverso.getClaseMovimiento()).isEqualTo(ClaseMovimiento.REVERSO);
        assertThat(reverso.getValor()).isEqualByComparingTo("500");
        assertThat(reverso.getSaldo()).isEqualByComparingTo("2000");
        assertThat(resultado.getClaseMovimiento()).isEqualTo(ClaseMovimiento.CORRECCION);
        assertThat(resultado.getMovimientoOrigenId()).isEqualTo(10L);
        assertThat(resultado.getSaldo()).isEqualByComparingTo("1700");
        assertThat(detalle.cuenta().getSaldoDisponible()).isEqualByComparingTo("1700");

    }

    @Test
    void noDebeCorregirDosVecesElMismoMovimiento() {

        when(movimientoDataProvider.findById(10L)).thenReturn(Optional.of(original()));
        when(cuentaDataProvider.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta("1700", true)));
        when(movimientoDataProvider.existeReverso(10L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(10L, datos("-200", "correccion-2")))
                .isInstanceOf(ConflictException.class);

        verify(movimientoDataProvider, never()).save(any());

    }

    @Test
    void noDebeGuardarUnaCorreccionQueGenereSobregiro() {

        when(movimientoDataProvider.findById(10L)).thenReturn(Optional.of(original()));
        when(cuentaDataProvider.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta("1500", true)));

        assertThatThrownBy(() -> service.update(10L, datos("-2100", "correccion-3")))
                .isInstanceOf(SaldoNoDisponibleException.class);

        verify(cuentaDataProvider, never()).save(any());
        verify(movimientoDataProvider, never()).save(any());

    }

    private void guardarMovimiento() {

        when(movimientoDataProvider.save(any(Movimiento.class))).thenAnswer(invocation ->
                new MovimientoDetalle(invocation.getArgument(0), "478758"));

    }

    private MovimientoCommand datos(String valor, String operacionId) {

        return new MovimientoCommand("478758", null, new BigDecimal(valor), FECHA, operacionId);

    }

    private Movimiento original() {

        return new Movimiento(10L, 1L, FECHA, TipoMovimiento.RETIRO, new BigDecimal("-500"),
                new BigDecimal("1500"), ClaseMovimiento.NORMAL, null, "retiro-original");

    }

    private CuentaDetalle cuenta(String saldo, boolean estado) {

        Cuenta cuenta = new Cuenta(1L, 1L, "478758", TipoCuenta.AHORROS,
                new BigDecimal("2000"), new BigDecimal(saldo), estado);

        return new CuentaDetalle(cuenta, new ClienteReferencia(1L, "CLI-001", "Jose Lema", true, 0));

    }

}
