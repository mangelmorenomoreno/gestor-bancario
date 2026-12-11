package com.gestorbancario.cuentas.integration.messaging;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository.ClienteReferenciaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.inbox.repository.InboxRepository;
import com.gestorbancario.cuentas.domain.event.ClienteEvent;
import com.gestorbancario.cuentas.infrastructure.main.GestorCuentasApplication;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@Testcontainers
@SpringBootTest(classes = GestorCuentasApplication.class)
class ClienteConsumerIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"));

    @Container
    @ServiceConnection
    static final RabbitMQContainer RABBIT =
            new RabbitMQContainer(DockerImageName.parse("rabbitmq:4.1-management"));

    @Autowired
    private ClienteReferenciaRepository clientes;

    @Autowired
    private InboxRepository inbox;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void debeConservarLaVersionMasRecienteAunqueLleguenEventosDesordenados() throws Exception {

        ClienteEvent reciente = evento(101L, 2L, "Nombre actualizado", false, "cliente.eliminado");
        ClienteEvent anterior = evento(101L, 0L, "Jose Lema", true, "cliente.creado");

        enviar(reciente);
        enviar(anterior);
        enviar(reciente);

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

            assertThat(inbox.existsById(reciente.eventId())).isTrue();
            assertThat(inbox.existsById(anterior.eventId())).isTrue();

            var cliente = clientes.findById(101L).orElseThrow();

            assertThat(cliente.getVersion()).isEqualTo(2L);
            assertThat(cliente.getNombre()).isEqualTo("Nombre actualizado");
            assertThat(cliente.isEstado()).isFalse();

        });

    }

    @Test
    void debeEnviarMensajesInvalidosALaColaDeErrores() {

        rabbitTemplate.send("clientes.events", "cliente.creado", MessageBuilder
                .withBody("{".getBytes(StandardCharsets.UTF_8))
                .setContentType("application/json")
                .build());

        assertThat(rabbitTemplate.receive("cuentas.clientes.dlq", 15000)).isNotNull();

    }

    private void enviar(ClienteEvent evento) throws Exception {

        rabbitTemplate.send("clientes.events", evento.eventType(), MessageBuilder
                .withBody(mapper.writeValueAsBytes(evento))
                .setContentType("application/json")
                .build());

    }

    private ClienteEvent evento(long id, long version, String nombre, boolean estado, String tipo) {

        return new ClienteEvent(UUID.randomUUID(), tipo, 1, version, Instant.now(),
                id, "CLI-INBOX-" + id, nombre, estado);

    }

}
