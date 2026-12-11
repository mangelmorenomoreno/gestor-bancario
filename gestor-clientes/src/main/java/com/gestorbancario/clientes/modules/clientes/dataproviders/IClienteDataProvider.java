package com.gestorbancario.clientes.modules.clientes.dataproviders;

import com.gestorbancario.clientes.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface IClienteDataProvider {

    Cliente save(Cliente cliente);

    Optional<Cliente> findByClienteId(String clienteId);

    Optional<Cliente> findByClienteIdForUpdate(String clienteId);

    Optional<Cliente> findByIdentificacion(String identificacion);

    List<Cliente> findAll(int page, int size);

}
