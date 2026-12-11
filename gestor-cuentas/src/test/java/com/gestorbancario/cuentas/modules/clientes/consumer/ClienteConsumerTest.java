package com.gestorbancario.cuentas.modules.clientes.consumer;

import com.gestorbancario.cuentas.domain.event.ClienteEvent;
import com.gestorbancario.cuentas.modules.clientes.usecase.SincronizarClienteUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ClienteConsumerTest {

    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private final SincronizarClienteUseCase useCase = mock(SincronizarClienteUseCase.class);
    private final ClienteConsumer consumer = new ClienteConsumer(mapper, useCase);

    @Test
    void debeLeerElEventoYDelegarLaSincronizacion() throws Exception {

        ClienteEvent evento = new ClienteEvent(UUID.randomUUID(), "cliente.creado", 1, 0L,
                Instant.parse("2026-12-10T22:00:00Z"), 1L, "CLI-001", "Jose Lema", true);

        consumer.recibir(mensaje(mapper.writeValueAsBytes(evento), "cliente.creado"));

        verify(useCase).execute(evento);

    }

    @Test
    void debeRechazarUnJsonInvalido() {

        assertThatThrownBy(() -> consumer.recibir(mensaje("{".getBytes(StandardCharsets.UTF_8),
                "cliente.creado"))).isInstanceOf(AmqpRejectAndDontRequeueException.class);

        verifyNoInteractions(useCase);

    }

    @Test
    void debeRechazarUnaVersionDeContratoDesconocida() {

        String json = """
                {
                    "eventId": "6bd8917f-d347-4c06-9bcd-1c0c4fa67d11",
                    "eventType": "cliente.creado",
                    "schemaVersion": 2,
                    "aggregateVersion": 0,
                    "occurredAt": "2026-12-10T22:00:00Z",
                    "id": 1,
                    "clienteId": "CLI-001",
                    "nombre": "Jose Lema",
                    "estado": true
                }
                """;

        assertThatThrownBy(() -> consumer.recibir(mensaje(json.getBytes(StandardCharsets.UTF_8),
                "cliente.creado"))).isInstanceOf(AmqpRejectAndDontRequeueException.class);

        verifyNoInteractions(useCase);

    }

    @Test
    void debeRechazarLaRutaSiNoCoincideConElTipo() throws Exception {

        ClienteEvent evento = new ClienteEvent(UUID.randomUUID(), "cliente.creado", 1, 0L,
                Instant.now(), 1L, "CLI-001", "Jose Lema", true);

        assertThatThrownBy(() -> consumer.recibir(mensaje(mapper.writeValueAsBytes(evento),
                "cliente.actualizado"))).isInstanceOf(AmqpRejectAndDontRequeueException.class);

        verifyNoInteractions(useCase);

    }

    private Message mensaje(byte[] cuerpo, String ruta) {

        MessageProperties propiedades = new MessageProperties();
        propiedades.setReceivedRoutingKey(ruta);

        return new Message(cuerpo, propiedades);

    }

}
