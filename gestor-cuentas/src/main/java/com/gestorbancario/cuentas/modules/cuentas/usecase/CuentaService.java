package com.gestorbancario.cuentas.modules.cuentas.usecase;

import com.gestorbancario.cuentas.domain.exception.ConflictException;
import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.CuentaDetalle;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IClienteReferenciaDataProvider;
import com.gestorbancario.cuentas.modules.cuentas.dataproviders.ICuentaDataProvider;
import com.gestorbancario.cuentas.modules.cuentas.usecase.command.CuentaCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CuentaService implements ICuentaService {

    private final ICuentaDataProvider cuentaDataProvider;
    private final IClienteReferenciaDataProvider clienteDataProvider;

    @Override
    @Transactional
    public CuentaDetalle create(CuentaCommand command) {

        validarCreacion(command);

        String numeroCuenta = command.numeroCuenta().strip();

        if (cuentaDataProvider.existsByNumeroCuenta(numeroCuenta)) {
            throw new ConflictException("CUENTA_DUPLICADA", "El número de cuenta ya está registrado");
        }

        ClienteReferencia cliente = buscarClienteActivo(command.clienteId());

        Cuenta cuenta = Cuenta.crear(cliente.id(), numeroCuenta, command.tipoCuenta(),
                command.saldoInicial(), command.estado());

        return cuentaDataProvider.save(cuenta);

    }

    @Override
    public CuentaDetalle findByNumeroCuenta(String numeroCuenta) {

        return cuentaDataProvider.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(this::cuentaNoEncontrada);

    }

    @Override
    public List<CuentaDetalle> findAll(String clienteId, int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Paginación inválida");
        }

        return cuentaDataProvider.findAll(clienteId, page, size);

    }

    @Override
    @Transactional
    public CuentaDetalle update(String numeroCuenta, CuentaCommand command) {

        if (command.tipoCuenta() == null || command.estado() == null) {
            throw new IllegalArgumentException("El tipo de cuenta y el estado son obligatorios");
        }

        return guardarCambios(numeroCuenta, command);

    }

    @Override
    @Transactional
    public CuentaDetalle patch(String numeroCuenta, CuentaCommand command) {

        return guardarCambios(numeroCuenta, command);

    }

    private CuentaDetalle guardarCambios(String numeroCuenta, CuentaCommand command) {

        CuentaDetalle detalle = cuentaDataProvider.findByNumeroCuentaForUpdate(numeroCuenta)
                .orElseThrow(this::cuentaNoEncontrada);

        Cuenta cuenta = detalle.cuenta();

        validarDatosFijos(detalle, command);

        if (command.tipoCuenta() != null) {
            cuenta.actualizarTipo(command.tipoCuenta());
        }

        if (Boolean.TRUE.equals(command.estado()) && !cuenta.isEstado()) {

            buscarClienteActivo(detalle.cliente().clienteId());
            cuenta.activar();

        } else if (Boolean.FALSE.equals(command.estado())) {
            cuenta.inactivar();
        }

        return cuentaDataProvider.save(cuenta);

    }

    private void validarDatosFijos(CuentaDetalle detalle, CuentaCommand command) {

        Cuenta cuenta = detalle.cuenta();

        if (command.numeroCuenta() != null && !cuenta.getNumeroCuenta().equals(command.numeroCuenta())) {
            throw new IllegalArgumentException("No se puede cambiar el número de cuenta");
        }

        if (command.clienteId() != null && !detalle.cliente().clienteId().equals(command.clienteId())) {
            throw new IllegalArgumentException("No se puede cambiar el titular de la cuenta");
        }

        if (command.saldoInicial() != null && cuenta.getSaldoInicial().compareTo(command.saldoInicial()) != 0) {
            throw new IllegalArgumentException("No se puede cambiar el saldo inicial");
        }

    }

    private void validarCreacion(CuentaCommand command) {

        if (command.numeroCuenta() == null || !command.numeroCuenta().matches("[0-9]{1,30}")
                || command.clienteId() == null || !command.clienteId().matches("[a-zA-Z0-9_-]{1,40}")
                || command.tipoCuenta() == null || command.saldoInicial() == null
                || command.estado() == null) {

            throw new IllegalArgumentException("Los datos de la cuenta son obligatorios y deben ser válidos");

        }

    }

    private ClienteReferencia buscarClienteActivo(String clienteId) {

        ClienteReferencia cliente = clienteDataProvider.findByClienteIdForRead(clienteId)
                .orElseThrow(() -> new ConflictException("CLIENTE_NO_SINCRONIZADO",
                        "El cliente no está disponible en el servicio de cuentas"));

        if (!cliente.estado()) {
            throw new ConflictException("CLIENTE_INACTIVO", "El cliente está inactivo");
        }

        return cliente;

    }

    private NotFoundException cuentaNoEncontrada() {

        return new NotFoundException("CUENTA_NO_ENCONTRADA", "Cuenta no encontrada");

    }

}
