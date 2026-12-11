package com.gestorbancario.clientes.integration.api;

import com.gestorbancario.clientes.crosscutting.persistence.cliente.repository.ClienteRepository;
import com.gestorbancario.clientes.infrastructure.main.GestorClientesApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(classes = GestorClientesApplication.class)
@AutoConfigureMockMvc
class ClienteApiIT {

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
    private ClienteRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void debeCompletarElCicloDeVidaDeUnCliente() throws Exception {

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos("CLI-IT-001", "100000001")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.claveHash").doesNotExist())
                .andExpect(jsonPath("$.data.contrasena").doesNotExist());

        String hash = repository.findByClienteId("CLI-IT-001").orElseThrow().getClaveHash();

        assertThat(hash).isNotEqualTo("1234");
        assertThat(passwordEncoder.matches("1234", hash)).isTrue();

        mockMvc.perform(get("/api/clientes/CLI-IT-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nombre").value("Jose Lema"));

        mockMvc.perform(put("/api/clientes/CLI-IT-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos("CLI-IT-001", "100000001")
                                .replace("Otavalo sn y principal", "Nueva dirección")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.direccion").value("Nueva dirección"));

        mockMvc.perform(patch("/api/clientes/CLI-IT-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"telefono\":\"098111111\",\"contrasena\":\"5678\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.telefono").value("098111111"));

        assertThat(passwordEncoder.matches("5678",
                repository.findByClienteId("CLI-IT-001").orElseThrow().getClaveHash())).isTrue();

        mockMvc.perform(delete("/api/clientes/CLI-IT-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.estado").value(false));

        mockMvc.perform(get("/api/clientes/CLI-IT-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.estado").value(false));

        assertThat(repository.findByClienteId("CLI-IT-001")).isPresent();

    }

    @Test
    void debeRechazarUnaIdentificacionDuplicada() throws Exception {

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos("CLI-IT-002", "100000002")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos("CLI-IT-003", "100000002")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("IDENTIFICACION_DUPLICADA"));

        assertThat(repository.findByClienteId("CLI-IT-003")).isEmpty();

    }

    private String datos(String clienteId, String identificacion) {

        return """
                {
                    "clienteId": "%s",
                    "nombre": "Jose Lema",
                    "genero": "MASCULINO",
                    "edad": 30,
                    "identificacion": "%s",
                    "direccion": "Otavalo sn y principal",
                    "telefono": "098254785",
                    "contrasena": "1234",
                    "estado": true
                }
                """.formatted(clienteId, identificacion);

    }

}
