package com.gestorbancario.cuentas.modules.clientes.dataproviders;

import java.util.UUID;

public interface IInboxDataProvider {

    boolean registrar(UUID eventId);

}
