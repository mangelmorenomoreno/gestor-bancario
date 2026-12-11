package com.gestorbancario.clientes.modules.clientes.usecase;

import com.gestorbancario.clientes.domain.model.Cliente;
import com.gestorbancario.clientes.modules.clientes.usecase.command.ClienteCommand;

import java.util.List;

public interface IClienteService {

    Cliente create(ClienteCommand command);

    Cliente findByClienteId(String clienteId);

    List<Cliente> findAll(int page, int size);

    Cliente update(String clienteId, ClienteCommand command);

    Cliente patch(String clienteId, ClienteCommand command);

    Cliente delete(String clienteId);

}
