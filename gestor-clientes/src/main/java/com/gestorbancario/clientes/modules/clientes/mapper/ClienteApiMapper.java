package com.gestorbancario.clientes.modules.clientes.mapper;

import com.gestorbancario.clientes.crosscutting.domain.request.cliente.ClientePatchRequest;
import com.gestorbancario.clientes.crosscutting.domain.request.cliente.ClienteRequest;
import com.gestorbancario.clientes.crosscutting.domain.response.cliente.ClienteResponse;
import com.gestorbancario.clientes.domain.model.Cliente;
import com.gestorbancario.clientes.modules.clientes.usecase.command.ClienteCommand;
import org.springframework.stereotype.Component;

@Component
public class ClienteApiMapper {

    public ClienteCommand toCommand(ClienteRequest request) {

        return new ClienteCommand(request.clienteId(), request.nombre(), request.genero(),
                request.edad(), request.identificacion(), request.direccion(), request.telefono(),
                request.contrasena(), request.estado());

    }

    public ClienteCommand toCommand(ClientePatchRequest request) {

        return new ClienteCommand(request.clienteId(), request.nombre(), request.genero(),
                request.edad(), request.identificacion(), request.direccion(), request.telefono(),
                request.contrasena(), request.estado());

    }

    public ClienteResponse toResponse(Cliente cliente) {

        return new ClienteResponse(cliente.getId(), cliente.getClienteId(), cliente.getNombre(),
                cliente.getGenero(), cliente.getEdad(), cliente.getIdentificacion(),
                cliente.getDireccion(), cliente.getTelefono(), cliente.isEstado());

    }

}
