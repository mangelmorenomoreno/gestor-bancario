package com.gestorbancario.clientes.integration.persistence;

import com.gestorbancario.clientes.crosscutting.persistence.cliente.entity.ClienteEntity;
import com.gestorbancario.clientes.crosscutting.persistence.cliente.mapper.ClienteMapper;
import com.gestorbancario.clientes.crosscutting.persistence.cliente.repository.ClienteRepository;
import com.gestorbancario.clientes.domain.enums.Genero;
import com.gestorbancario.clientes.domain.model.Cliente;
import com.gestorbancario.clientes.infrastructure.main.GestorClientesApplication;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@DataJpaTest
@ContextConfiguration(classes = GestorClientesApplication.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ClienteRepositoryIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"));

    @Autowired
    private ClienteRepository repository;

    @Autowired
    private EntityManager entityManager;

    private final ClienteMapper mapper = new ClienteMapper();

    @Test
    void debeGuardarPersonaYClienteConLaMismaClave() {

        ClienteEntity guardado = repository.saveAndFlush(mapper.toEntity(crearCliente("CLI-001", "1234567890")));
        Long id = guardado.getId();

        entityManager.clear();

        Cliente cliente = mapper.toDomain(repository.findByClienteId("CLI-001").orElseThrow());

        assertThat(cliente.getId()).isEqualTo(id);
        assertThat(cliente.getNombre()).isEqualTo("Jose Lema");
        assertThat(cliente.getTelefono()).isEqualTo("098254785");
        assertThat(cliente.getClaveHash()).isEqualTo("hash-de-prueba");
        assertThat(cliente.isEstado()).isTrue();

    }

    @Test
    void noDebePermitirIdentificacionDuplicada() {

        repository.saveAndFlush(mapper.toEntity(crearCliente("CLI-001", "1234567890")));

        assertThatThrownBy(() -> repository.saveAndFlush(
                mapper.toEntity(crearCliente("CLI-002", "1234567890"))))
                .isInstanceOf(DataIntegrityViolationException.class);

    }

    @Test
    void noDebePermitirClienteIdDuplicado() {

        repository.saveAndFlush(mapper.toEntity(crearCliente("CLI-001", "1234567890")));

        assertThatThrownBy(() -> repository.saveAndFlush(
                mapper.toEntity(crearCliente("CLI-001", "9876543210"))))
                .isInstanceOf(DataIntegrityViolationException.class);

    }

    private Cliente crearCliente(String clienteId, String identificacion) {

        return new Cliente(null, "Jose Lema", Genero.MASCULINO, 30,
                identificacion, "Otavalo sn y principal", "098254785",
                clienteId, "hash-de-prueba", true, 0);

    }

}
