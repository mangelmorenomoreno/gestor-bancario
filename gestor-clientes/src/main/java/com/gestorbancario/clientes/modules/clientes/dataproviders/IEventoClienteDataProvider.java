package com.gestorbancario.clientes.modules.clientes.dataproviders;

import com.gestorbancario.clientes.domain.event.TipoEventoCliente;
import com.gestorbancario.clientes.domain.model.Cliente;

public interface IEventoClienteDataProvider {

    void registrar(Cliente cliente, TipoEventoCliente tipo);

}
