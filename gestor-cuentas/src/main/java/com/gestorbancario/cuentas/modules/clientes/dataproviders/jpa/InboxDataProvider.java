package com.gestorbancario.cuentas.modules.clientes.dataproviders.jpa;

import com.gestorbancario.cuentas.crosscutting.persistence.inbox.repository.InboxRepository;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IInboxDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class InboxDataProvider implements IInboxDataProvider {

    private final InboxRepository repository;

    @Override
    public boolean registrar(UUID eventId) {

        return repository.registrar(eventId) == 1;

    }

}
