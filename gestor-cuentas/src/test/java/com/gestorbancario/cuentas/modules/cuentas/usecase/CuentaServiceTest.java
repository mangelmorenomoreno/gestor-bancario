package com.gestorbancario.cuentas.modules.cuentas.usecase;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.exception.ConflictException;
import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.CuentaDetalle;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IClienteReferenciaDataProvider;
import com.gestorbancario.cuentas.modules.cuentas.dataproviders.ICuentaDataProvider;
import com.gestorbancario.cuentas.modules.cuentas.usecase.command.CuentaCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuentaServiceTest {

    @Mock
    private ICuentaDataProvider cuentaDataProvider;

    @Mock
    private IClienteReferenciaDataProvider clienteDataProvider;

    @InjectMocks
    private CuentaService service;

    @Test
    void debeCrearCuentaConSaldoInicial() {

        when(clienteDataProvider.findByClienteIdForRead("CLI-001"))
                .thenReturn(Optional.of(cliente(true)));
        when(cuentaDataProvider.save(any(Cuenta.class))).thenAnswer(invocation ->
                new CuentaDetalle(invocation.getArgument(0), cliente(true)));

        Cuenta cuenta = service.create(datos()).cuenta();

        assertThat(cuenta.getNumeroCuenta()).isEqualTo("478758");
        assertThat(cuenta.getSaldoInicial()).isEqualByComparingTo("2000");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("2000");
        assertThat(cuenta.getClienteId()).isEqualTo(1L);

    }

    @Test
    void noDebeCrearCuentaDuplicada() {

        when(cuentaDataProvider.existsByNumeroCuenta("478758")).thenReturn(true);

        assertThatThrownBy(() -> service.create(datos()))
                .isInstanceOf(ConflictException.class)
                .hasMessage("El número de cuenta ya está registrado");

        verify(cuentaDataProvider, never()).save(any());

    }

    @Test
    void debeInformarCuandoElClienteNoEstaSincronizado() {

        assertThatThrownBy(() -> service.create(datos()))
                .isInstanceOf(ConflictException.class)
                .hasMessage("El cliente no está disponible en el servicio de cuentas");

        verify(cuentaDataProvider, never()).save(any());

    }

    @Test
    void noDebeCrearCuentaParaClienteInactivo() {

        when(clienteDataProvider.findByClienteIdForRead("CLI-001"))
                .thenReturn(Optional.of(cliente(false)));

        assertThatThrownBy(() -> service.create(datos()))
                .isInstanceOf(ConflictException.class)
                .hasMessage("El cliente está inactivo");

        verify(cuentaDataProvider, never()).save(any());

    }

    @Test
    void noDebeAceptarSaldoInicialNegativo() {

        when(clienteDataProvider.findByClienteIdForRead("CLI-001"))
                .thenReturn(Optional.of(cliente(true)));

        CuentaCommand datos = new CuentaCommand("478758", "CLI-001", TipoCuenta.AHORROS,
                new BigDecimal("-1"), true);

        assertThatThrownBy(() -> service.create(datos)).isInstanceOf(IllegalArgumentException.class);

        verify(cuentaDataProvider, never()).save(any());

    }

    @Test
    void debeConsultarCuentaPorNumero() {

        when(cuentaDataProvider.findByNumeroCuenta("478758")).thenReturn(Optional.of(detalle(true)));

        assertThat(service.findByNumeroCuenta("478758").cliente().clienteId()).isEqualTo("CLI-001");

    }

    @Test
    void debeConsultarCuentasPorCliente() {

        when(cuentaDataProvider.findAll("CLI-001", 0, 20)).thenReturn(List.of(detalle(true)));

        assertThat(service.findAll("CLI-001", 0, 20)).hasSize(1);

        assertThatThrownBy(() -> service.findAll(null, -1, 20))
                .isInstanceOf(IllegalArgumentException.class);

    }

    @Test
    void debeInformarCuentaNoEncontrada() {

        assertThatThrownBy(() -> service.findByNumeroCuenta("999999"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Cuenta no encontrada");

    }

    @Test
    void debeActualizarTipoYEstadoSinAlterarLosSaldos() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758"))
                .thenReturn(Optional.of(detalle(true)));
        when(cuentaDataProvider.save(any(Cuenta.class))).thenAnswer(invocation ->
                new CuentaDetalle(invocation.getArgument(0), cliente(true)));

        CuentaCommand cambios = new CuentaCommand(null, null, TipoCuenta.CORRIENTE, null, false);

        Cuenta cuenta = service.update("478758", cambios).cuenta();

        assertThat(cuenta.getTipoCuenta()).isEqualTo(TipoCuenta.CORRIENTE);
        assertThat(cuenta.isEstado()).isFalse();
        assertThat(cuenta.getSaldoInicial()).isEqualByComparingTo("2000");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("1425");

    }

    @Test
    void debeActualizarSoloElEstadoConPatch() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758"))
                .thenReturn(Optional.of(detalle(true)));
        when(cuentaDataProvider.save(any(Cuenta.class))).thenAnswer(invocation ->
                new CuentaDetalle(invocation.getArgument(0), cliente(true)));

        Cuenta cuenta = service.patch("478758", new CuentaCommand(null, null, null, null, false)).cuenta();

        assertThat(cuenta.isEstado()).isFalse();
        assertThat(cuenta.getTipoCuenta()).isEqualTo(TipoCuenta.AHORROS);

    }

    @Test
    void noDebeCambiarElSaldoInicial() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758"))
                .thenReturn(Optional.of(detalle(true)));

        assertThatThrownBy(() -> service.patch("478758",
                new CuentaCommand(null, null, null, new BigDecimal("3000"), null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se puede cambiar el saldo inicial");

        verify(cuentaDataProvider, never()).save(any());

    }

    @Test
    void noDebeCambiarNumeroNiTitular() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758"))
                .thenReturn(Optional.of(detalle(true)));

        assertThatThrownBy(() -> service.patch("478758",
                new CuentaCommand("999999", null, null, null, null)))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> service.patch("478758",
                new CuentaCommand(null, "CLI-002", null, null, null)))
                .isInstanceOf(IllegalArgumentException.class);

        verify(cuentaDataProvider, never()).save(any());

    }

    @Test
    void noDebeReactivarCuentaDeClienteInactivo() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758"))
                .thenReturn(Optional.of(detalle(false)));
        when(clienteDataProvider.findByClienteIdForRead("CLI-001"))
                .thenReturn(Optional.of(cliente(false)));

        assertThatThrownBy(() -> service.patch("478758",
                new CuentaCommand(null, null, null, null, true)))
                .isInstanceOf(ConflictException.class);

        verify(cuentaDataProvider, never()).save(any());

    }

    @Test
    void debeReactivarCuentaDeClienteActivo() {

        when(cuentaDataProvider.findByNumeroCuentaForUpdate("478758"))
                .thenReturn(Optional.of(detalle(false)));
        when(clienteDataProvider.findByClienteIdForRead("CLI-001"))
                .thenReturn(Optional.of(cliente(true)));
        when(cuentaDataProvider.save(any(Cuenta.class))).thenAnswer(invocation ->
                new CuentaDetalle(invocation.getArgument(0), cliente(true)));

        assertThat(service.patch("478758",
                new CuentaCommand(null, null, null, null, true)).cuenta().isEstado()).isTrue();

    }

    private CuentaCommand datos() {

        return new CuentaCommand("478758", "CLI-001", TipoCuenta.AHORROS,
                new BigDecimal("2000"), true);

    }

    private ClienteReferencia cliente(boolean estado) {

        return new ClienteReferencia(1L, "CLI-001", "Jose Lema", estado, 0);

    }

    private CuentaDetalle detalle(boolean estado) {

        Cuenta cuenta = new Cuenta(1L, 1L, "478758", TipoCuenta.AHORROS,
                new BigDecimal("2000"), new BigDecimal("1425"), estado);

        return new CuentaDetalle(cuenta, cliente(true));

    }

}
