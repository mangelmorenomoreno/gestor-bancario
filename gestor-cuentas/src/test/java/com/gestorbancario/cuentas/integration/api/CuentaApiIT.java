package com.gestorbancario.cuentas.integration.api;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository.ClienteReferenciaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.repository.CuentaRepository;
import com.gestorbancario.cuentas.domain.event.ClienteEvent;
import com.gestorbancario.cuentas.infrastructure.main.GestorCuentasApplication;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(classes = GestorCuentasApplication.class)
@AutoConfigureMockMvc
class CuentaApiIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"));

    @Container
    @ServiceConnection
    static final RabbitMQContainer RABBIT =
            new RabbitMQContainer(DockerImageName.parse("rabbitmq:4.1-management"));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CuentaRepository repository;

    @Autowired
    private ClienteReferenciaRepository clientes;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void debeCrearYActualizarCuentasConClienteSincronizado() throws Exception {

        sincronizarCliente(201L, "CLI-201", true);

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos("478758", "CLI-201", 2000)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.saldoDisponible").value(2000));

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos("585545", "CLI-201", 1000)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/cuentas").param("clienteId", "CLI-201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        mockMvc.perform(put("/api/cuentas/478758")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipoCuenta\":\"CORRIENTE\",\"estado\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tipoCuenta").value("CORRIENTE"));

        mockMvc.perform(patch("/api/cuentas/478758")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.estado").value(false));

        var cuenta = repository.findByNumeroCuenta("478758").orElseThrow();

        assertThat(cuenta.getSaldoInicial()).isEqualByComparingTo("2000");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("2000");
        assertThat(cuenta.isEstado()).isFalse();

    }

    @Test
    void debeRechazarCuentasSinClienteActivo() throws Exception {

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos("496825", "CLI-202", 540)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CLIENTE_NO_SINCRONIZADO"));

        sincronizarCliente(202L, "CLI-202", false);

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos("496825", "CLI-202", 540)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CLIENTE_INACTIVO"));

        assertThat(repository.findByNumeroCuenta("496825")).isEmpty();

    }

    @Test
    void debeRechazarNumeroDeCuentaDuplicado() throws Exception {

        sincronizarCliente(203L, "CLI-203", true);

        String datos = datos("225487", "CLI-203", 100);

        mockMvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON).content(datos))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON).content(datos))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CUENTA_DUPLICADA"));

    }

    private void sincronizarCliente(long id, String clienteId, boolean estado) throws Exception {

        ClienteEvent evento = new ClienteEvent(UUID.randomUUID(), "cliente.creado", 1, 0L,
                Instant.now(), id, clienteId, "Cliente de prueba", estado);

        rabbitTemplate.send("clientes.events", evento.eventType(), MessageBuilder
                .withBody(mapper.writeValueAsBytes(evento))
                .setContentType("application/json")
                .build());

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(clientes.findById(id)).isPresent());

    }

    private String datos(String numeroCuenta, String clienteId, int saldo) {

        return """
                {
                    "numeroCuenta": "%s",
                    "clienteId": "%s",
                    "tipoCuenta": "AHORROS",
                    "saldoInicial": %d,
                    "estado": true
                }
                """.formatted(numeroCuenta, clienteId, saldo);

    }

}
