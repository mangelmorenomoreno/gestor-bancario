package com.gestorbancario.cuentas.modules.clientes.consumer;

import com.gestorbancario.cuentas.domain.event.ClienteEvent;
import com.gestorbancario.cuentas.modules.clientes.usecase.SincronizarClienteUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class ClienteConsumer {

    private final ObjectMapper objectMapper;
    private final SincronizarClienteUseCase useCase;

    @RabbitListener(queues = "cuentas.clientes.queue")
    public void recibir(Message message) {

        ClienteEvent event;

        try {

            event = objectMapper.readValue(message.getBody(), ClienteEvent.class);

            if (event == null || !event.eventType().equals(message.getMessageProperties().getReceivedRoutingKey())) {
                throw new IllegalArgumentException("El tipo de evento no corresponde a la ruta");
            }

        } catch (IOException | IllegalArgumentException ex) {

            throw new AmqpRejectAndDontRequeueException("Evento de cliente inválido", ex);

        }

        useCase.execute(event);

    }

}
