package com.gestorbancario.cuentas.modules.clientes.dataproviders;

import com.gestorbancario.cuentas.domain.model.ClienteReferencia;

import java.util.Optional;

public interface IClienteReferenciaDataProvider {

    Optional<ClienteReferencia> findByClienteId(String clienteId);

    Optional<ClienteReferencia> findByClienteIdForRead(String clienteId);

    void actualizar(ClienteReferencia cliente);

}
