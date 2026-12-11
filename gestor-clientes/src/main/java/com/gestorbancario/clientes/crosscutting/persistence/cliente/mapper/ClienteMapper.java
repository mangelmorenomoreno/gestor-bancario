package com.gestorbancario.clientes.crosscutting.persistence.cliente.mapper;

import com.gestorbancario.clientes.crosscutting.persistence.cliente.entity.ClienteEntity;
import com.gestorbancario.clientes.domain.model.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toDomain(ClienteEntity entity) {

        return new Cliente(
                entity.getId(), entity.getNombre(), entity.getGenero(), entity.getEdad(),
                entity.getIdentificacion(), entity.getDireccion(), entity.getTelefono(),
                entity.getClienteId(), entity.getClaveHash(), entity.isEstado(), entity.getVersion()
        );

    }

    public ClienteEntity toEntity(Cliente cliente) {

        return new ClienteEntity(
                cliente.getNombre(), cliente.getGenero(), cliente.getEdad(),
                cliente.getIdentificacion(), cliente.getDireccion(), cliente.getTelefono(),
                cliente.getClienteId(), cliente.getClaveHash(), cliente.isEstado()
        );

    }

    public void updateEntity(Cliente cliente, ClienteEntity entity) {

        if (!entity.getClienteId().equals(cliente.getClienteId())) {
            throw new IllegalArgumentException("No se puede cambiar el identificador del cliente");
        }

        entity.actualizarDatos(cliente.getNombre(), cliente.getGenero(), cliente.getEdad(),
                cliente.getIdentificacion(), cliente.getDireccion(), cliente.getTelefono());

        entity.actualizarClave(cliente.getClaveHash());
        entity.actualizarEstado(cliente.isEstado());

    }

}
