package com.gestorbancario.clientes.infrastructure.messaging;

import com.gestorbancario.clientes.crosscutting.persistence.outbox.entity.OutboxEntity;
import com.gestorbancario.clientes.crosscutting.persistence.outbox.repository.OutboxRepository;
import com.gestorbancario.clientes.domain.event.ClienteEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class OutboxPublisherTest {

    private final OutboxRepository repository = mock(OutboxRepository.class);
    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final OutboxPublisher publisher = new OutboxPublisher(repository, rabbitTemplate, objectMapper);

    @Test
    void debeMarcarPublicadoSoloCuandoRabbitConfirma() {

        OutboxEntity evento = evento();
        when(repository.findPendiente()).thenReturn(Optional.of(evento));

        confirmar(true);

        assertThat(publisher.publicarPendiente()).isTrue();
        assertThat(evento.getPublicadoEn()).isNotNull();
        assertThat(evento.getIntentos()).isZero();

    }

    @Test
    void debeReprogramarCuandoRabbitNoConfirma() {

        OutboxEntity evento = evento();
        when(repository.findPendiente()).thenReturn(Optional.of(evento));

        confirmar(false);

        assertThat(publisher.publicarPendiente()).isTrue();
        assertThat(evento.getPublicadoEn()).isNull();
        assertThat(evento.getIntentos()).isEqualTo(1);
        assertThat(evento.getProximoIntento()).isAfter(evento.getOccurredAt());

    }

    @Test
    void noDebePublicarSiNoHayEventos() {

        when(repository.findPendiente()).thenReturn(Optional.empty());

        assertThat(publisher.publicarPendiente()).isFalse();

        verifyNoInteractions(rabbitTemplate);

    }

    private void confirmar(boolean ack) {

        doAnswer(invocation -> {

            CorrelationData correlacion = invocation.getArgument(3);
            correlacion.getFuture().complete(new CorrelationData.Confirm(ack, null));

            return null;

        }).when(rabbitTemplate).send(eq("clientes.events"), eq("cliente.creado"),
                any(Message.class), any(CorrelationData.class));

    }

    private OutboxEntity evento() {

        return new OutboxEntity(new ClienteEvent(UUID.randomUUID(), "cliente.creado", 1,
                0, Instant.now(), 1L, "CLI-001", "Jose Lema", true));

    }

}
