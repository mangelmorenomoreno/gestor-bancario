package com.gestorbancario.clientes.modules.clientes.usecase;

import com.gestorbancario.clientes.domain.event.TipoEventoCliente;
import com.gestorbancario.clientes.domain.exception.ConflictException;
import com.gestorbancario.clientes.domain.exception.NotFoundException;
import com.gestorbancario.clientes.domain.model.Cliente;
import com.gestorbancario.clientes.modules.clientes.dataproviders.IClaveDataProvider;
import com.gestorbancario.clientes.modules.clientes.dataproviders.IClienteDataProvider;
import com.gestorbancario.clientes.modules.clientes.dataproviders.IEventoClienteDataProvider;
import com.gestorbancario.clientes.modules.clientes.usecase.command.ClienteCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService implements IClienteService {

    private final IClienteDataProvider clienteDataProvider;
    private final IClaveDataProvider claveDataProvider;
    private final IEventoClienteDataProvider eventoDataProvider;

    @Override
    @Transactional
    public Cliente create(ClienteCommand command) {

        validarDatos(command);

        String clienteId = command.clienteId() == null
                ? UUID.randomUUID().toString()
                : command.clienteId().strip();

        if (!clienteId.matches("[a-zA-Z0-9_-]{1,40}")) {
            throw new IllegalArgumentException("Identificador de cliente inválido");
        }

        if (command.clave() == null) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        if (clienteDataProvider.findByClienteId(clienteId).isPresent()) {
            throw new ConflictException("CLIENTE_DUPLICADO", "El cliente ya existe");
        }

        Cliente cliente = new Cliente(null, command.nombre(), command.genero(), command.edad(),
                command.identificacion(), command.direccion(), command.telefono(),
                clienteId, claveDataProvider.encode(command.clave()), command.estado(), 0);

        validarIdentificacion(cliente);

        Cliente guardado = clienteDataProvider.save(cliente);
        eventoDataProvider.registrar(guardado, TipoEventoCliente.CREADO);

        return guardado;

    }

    @Override
    public Cliente findByClienteId(String clienteId) {

        return clienteDataProvider.findByClienteId(clienteId)
                .orElseThrow(this::clienteNoEncontrado);

    }

    @Override
    public List<Cliente> findAll(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Paginación inválida");
        }

        return clienteDataProvider.findAll(page, size);

    }

    @Override
    @Transactional
    public Cliente update(String clienteId, ClienteCommand command) {

        validarDatos(command);

        Cliente actual = buscarParaActualizar(clienteId);

        return guardarCambios(actual, command);

    }

    @Override
    @Transactional
    public Cliente patch(String clienteId, ClienteCommand command) {

        Cliente actual = buscarParaActualizar(clienteId);

        ClienteCommand cambios = new ClienteCommand(command.clienteId(),
                command.nombre() == null ? actual.getNombre() : command.nombre(),
                command.genero() == null ? actual.getGenero() : command.genero(),
                command.edad() == null ? actual.getEdad() : command.edad(),
                command.identificacion() == null ? actual.getIdentificacion() : command.identificacion(),
                command.direccion() == null ? actual.getDireccion() : command.direccion(),
                command.telefono() == null ? actual.getTelefono() : command.telefono(),
                command.clave(),
                command.estado() == null ? actual.isEstado() : command.estado());

        return guardarCambios(actual, cambios);

    }

    @Override
    @Transactional
    public Cliente delete(String clienteId) {

        Cliente cliente = buscarParaActualizar(clienteId);

        if (!cliente.isEstado()) {
            return cliente;
        }

        cliente.inactivar();

        Cliente guardado = clienteDataProvider.save(cliente);
        eventoDataProvider.registrar(guardado, TipoEventoCliente.ELIMINADO);

        return guardado;

    }

    private Cliente guardarCambios(Cliente actual, ClienteCommand command) {

        if (command.clienteId() != null && !actual.getClienteId().equals(command.clienteId().strip())) {
            throw new IllegalArgumentException("No se puede cambiar el identificador del cliente");
        }

        String claveHash = command.clave() == null
                ? actual.getClaveHash()
                : claveDataProvider.encode(command.clave());

        Cliente cliente = new Cliente(actual.getId(), command.nombre(), command.genero(), command.edad(),
                command.identificacion(), command.direccion(), command.telefono(),
                actual.getClienteId(), claveHash, command.estado(), actual.getVersion());

        validarIdentificacion(cliente);

        Cliente guardado = clienteDataProvider.save(cliente);

        if (guardado.getVersion() > actual.getVersion()) {
            eventoDataProvider.registrar(guardado, TipoEventoCliente.ACTUALIZADO);
        }

        return guardado;

    }

    private void validarIdentificacion(Cliente cliente) {

        clienteDataProvider.findByIdentificacion(cliente.getIdentificacion())
                .filter(registro -> !registro.getId().equals(cliente.getId()))
                .ifPresent(registro -> {
                    throw new ConflictException("IDENTIFICACION_DUPLICADA", "La identificación ya está registrada");
                });

    }

    private void validarDatos(ClienteCommand command) {

        if (command.nombre() == null || command.genero() == null || command.edad() == null
                || command.identificacion() == null || command.direccion() == null
                || command.telefono() == null || command.estado() == null) {

            throw new IllegalArgumentException("Los datos del cliente son obligatorios");

        }

    }

    private Cliente buscarParaActualizar(String clienteId) {

        return clienteDataProvider.findByClienteIdForUpdate(clienteId)
                .orElseThrow(this::clienteNoEncontrado);

    }

    private NotFoundException clienteNoEncontrado() {

        return new NotFoundException("CLIENTE_NO_ENCONTRADO", "Cliente no encontrado");

    }

}
