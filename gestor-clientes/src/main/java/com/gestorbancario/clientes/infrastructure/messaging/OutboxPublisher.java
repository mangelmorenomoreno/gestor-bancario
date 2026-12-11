package com.gestorbancario.clientes.infrastructure.messaging;

import com.gestorbancario.clientes.crosscutting.persistence.outbox.entity.OutboxEntity;
import com.gestorbancario.clientes.crosscutting.persistence.outbox.repository.OutboxRepository;
import com.gestorbancario.clientes.infrastructure.configuration.RabbitConfiguration;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public boolean publicarPendiente() {

        OutboxEntity registro = repository.findPendiente().orElse(null);

        if (registro == null) {
            return false;
        }

        try {

            CorrelationData correlacion = new CorrelationData(registro.getEventId().toString());

            var mensaje = MessageBuilder
                    .withBody(objectMapper.writeValueAsBytes(registro.toEvent()))
                    .setContentType("application/json")
                    .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                    .setMessageId(registro.getEventId().toString())
                    .build();

            rabbitTemplate.send(RabbitConfiguration.EXCHANGE, registro.getEventType(), mensaje, correlacion);

            var confirmacion = correlacion.getFuture().get(5, TimeUnit.SECONDS);

            if (!confirmacion.isAck() || correlacion.getReturned() != null) {
                throw new IllegalStateException("Mensaje no confirmado o sin destino");
            }

            registro.marcarPublicado(Instant.now());

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();
            registro.reintentar(Instant.now());

        } catch (Exception ex) {

            registro.reintentar(Instant.now());
            log.warn("No se publicó el evento {}. Intento {}", registro.getEventId(), registro.getIntentos());

        }

        return true;

    }

}
