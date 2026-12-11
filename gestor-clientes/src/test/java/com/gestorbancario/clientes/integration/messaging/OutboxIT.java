package com.gestorbancario.clientes.integration.messaging;

import com.gestorbancario.clientes.crosscutting.persistence.cliente.repository.ClienteRepository;
import com.gestorbancario.clientes.crosscutting.persistence.outbox.repository.OutboxRepository;
import com.gestorbancario.clientes.domain.enums.Genero;
import com.gestorbancario.clientes.domain.event.ClienteEvent;
import com.gestorbancario.clientes.infrastructure.main.GestorClientesApplication;
import com.gestorbancario.clientes.infrastructure.messaging.OutboxPublisher;
import com.gestorbancario.clientes.modules.clientes.usecase.IClienteService;
import com.gestorbancario.clientes.modules.clientes.usecase.command.ClienteCommand;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(classes = GestorClientesApplication.class, properties = "gestor.outbox.enabled=false")
class OutboxIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"));

    @Container
    @ServiceConnection
    static final RabbitMQContainer RABBIT =
            new RabbitMQContainer(DockerImageName.parse("rabbitmq:4.1-management"));

    @Autowired
    private IClienteService clienteService;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private OutboxRepository repository;

    @Autowired
    private OutboxPublisher publisher;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void debePublicarCreacionActualizacionEInactivacion() throws Exception {

        var cliente = clienteService.create(datos("CLI-OUTBOX-1", "900000001"));

        ClienteEvent creado = publicar();
        assertThat(creado.eventType()).isEqualTo("cliente.creado");
        assertThat(creado.id()).isEqualTo(cliente.getId());
        assertThat(creado.estado()).isTrue();

        clienteService.patch(cliente.getClienteId(), new ClienteCommand(null, "Nombre actualizado",
                null, null, null, null, null, null, null));

        ClienteEvent actualizado = publicar();
        assertThat(actualizado.eventType()).isEqualTo("cliente.actualizado");
        assertThat(actualizado.nombre()).isEqualTo("Nombre actualizado");
        assertThat(actualizado.aggregateVersion()).isGreaterThan(creado.aggregateVersion());

        clienteService.delete(cliente.getClienteId());

        ClienteEvent eliminado = publicar();
        assertThat(eliminado.eventType()).isEqualTo("cliente.eliminado");
        assertThat(eliminado.estado()).isFalse();
        assertThat(eliminado.aggregateVersion()).isGreaterThan(actualizado.aggregateVersion());

    }

    @Test
    void debeRevertirClienteYOutboxEnLaMismaTransaccion() {

        long cantidad = repository.count();

        transactionTemplate.executeWithoutResult(status -> {

            clienteService.create(datos("CLI-OUTBOX-2", "900000002"));
            status.setRollbackOnly();

        });

        assertThat(clienteRepository.findByClienteId("CLI-OUTBOX-2")).isEmpty();
        assertThat(repository.count()).isEqualTo(cantidad);

    }

    private ClienteEvent publicar() throws Exception {

        assertThat(publisher.publicarPendiente()).isTrue();

        var mensaje = rabbitTemplate.receive("cuentas.clientes.queue", 5000);

        assertThat(mensaje).isNotNull();

        var evento = mapper.readValue(mensaje.getBody(), ClienteEvent.class);

        assertThat(repository.findById(evento.eventId()).orElseThrow().getPublicadoEn()).isNotNull();
        assertThat(new String(mensaje.getBody(), java.nio.charset.StandardCharsets.UTF_8))
                .doesNotContain("claveHash", "contrasena", "identificacion", "telefono");

        return evento;

    }

    private ClienteCommand datos(String clienteId, String identificacion) {

        return new ClienteCommand(clienteId, "Jose Lema", Genero.MASCULINO, 30,
                identificacion, "Otavalo sn y principal", "098254785", "1234", true);

    }

}
