package com.gestorbancario.cuentas.modules.clientes.usecase;

import com.gestorbancario.cuentas.domain.event.ClienteEvent;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IClienteReferenciaDataProvider;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IInboxDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SincronizarClienteUseCase {

    private final IInboxDataProvider inboxDataProvider;
    private final IClienteReferenciaDataProvider clienteDataProvider;

    @Transactional
    public void execute(ClienteEvent event) {

        if (!inboxDataProvider.registrar(event.eventId())) {
            return;
        }

        clienteDataProvider.actualizar(event.toReferencia());

    }

}
