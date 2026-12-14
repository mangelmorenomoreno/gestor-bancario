package com.gestorbancario.clientes.modules.clientes.dataproviders.jpa;

import com.gestorbancario.clientes.crosscutting.persistence.outbox.entity.OutboxEntity;
import com.gestorbancario.clientes.crosscutting.persistence.outbox.repository.OutboxRepository;
import com.gestorbancario.clientes.domain.event.ClienteEvent;
import com.gestorbancario.clientes.domain.event.TipoEventoCliente;
import com.gestorbancario.clientes.domain.model.Cliente;
import com.gestorbancario.clientes.modules.clientes.dataproviders.IEventoClienteDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EventoClienteDataProvider implements IEventoClienteDataProvider {

    private final OutboxRepository repository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(Cliente cliente, TipoEventoCliente tipo) {

        ClienteEvent event = new ClienteEvent(UUID.randomUUID(), tipo.getRoutingKey(), 1,
                cliente.getVersion(), Instant.now(), cliente.getId(), cliente.getClienteId(),
                cliente.getNombre(), cliente.isEstado());

        repository.save(new OutboxEntity(event));

    }

}
