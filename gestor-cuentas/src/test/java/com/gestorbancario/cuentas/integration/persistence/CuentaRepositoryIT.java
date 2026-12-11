package com.gestorbancario.cuentas.integration.persistence;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.entity.ClienteReferenciaEntity;
import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository.ClienteReferenciaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.entity.CuentaEntity;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.mapper.CuentaMapper;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.repository.CuentaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.mapper.MovimientoMapper;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.repository.MovimientoRepository;
import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.infrastructure.main.GestorCuentasApplication;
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

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@DataJpaTest
@ContextConfiguration(classes = GestorCuentasApplication.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CuentaRepositoryIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"));

    @Autowired
    private ClienteReferenciaRepository clienteRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private EntityManager entityManager;

    private final CuentaMapper cuentaMapper = new CuentaMapper();
    private final MovimientoMapper movimientoMapper = new MovimientoMapper();

    @Test
    void debeGuardarCuentaYMovimientoConSaldoActualizado() {

        Long id = crearCuenta("478758").getId();

        entityManager.clear();

        CuentaEntity entity = cuentaRepository.findByIdForUpdate(id).orElseThrow();
        Cuenta cuenta = cuentaMapper.toDomain(entity);
        Movimiento movimiento = cuenta.registrarMovimiento(
                new BigDecimal("-575"), Instant.parse("2022-02-10T12:00:00Z"));

        cuentaMapper.updateEntity(cuenta, entity);
        cuentaRepository.saveAndFlush(entity);
        movimientoRepository.saveAndFlush(movimientoMapper.toEntity(movimiento, entity));

        entityManager.clear();

        assertThat(cuentaRepository.findById(id).orElseThrow().getSaldoDisponible())
                .isEqualByComparingTo("1425");

        assertThat(movimientoRepository.findByCuenta_IdOrderByFechaAscIdAsc(id))
                .singleElement()
                .satisfies(registro -> {

                    assertThat(registro.getValor()).isEqualByComparingTo("-575");
                    assertThat(registro.getSaldo()).isEqualByComparingTo("1425");

                });

    }

    @Test
    void noDebePermitirNumeroDeCuentaDuplicado() {

        CuentaEntity primera = crearCuenta("478758");

        Cuenta segunda = Cuenta.crear(1L, "478758", TipoCuenta.AHORROS,
                new BigDecimal("100"), true);

        assertThatThrownBy(() -> cuentaRepository.saveAndFlush(
                cuentaMapper.toEntity(segunda, primera.getCliente())))
                .isInstanceOf(DataIntegrityViolationException.class);

    }

    @Test
    void laBaseDeDatosNoDebeAceptarSaldoNegativo() {

        CuentaEntity cuenta = crearCuenta("478758");
        cuenta.actualizarSaldo(new BigDecimal("-1"));

        assertThatThrownBy(() -> cuentaRepository.saveAndFlush(cuenta))
                .isInstanceOf(DataIntegrityViolationException.class);

    }

    private CuentaEntity crearCuenta(String numeroCuenta) {

        ClienteReferenciaEntity cliente = clienteRepository.saveAndFlush(
                new ClienteReferenciaEntity(new ClienteReferencia(1L, "CLI-001", "Jose Lema", true, 0))
        );

        Cuenta cuenta = Cuenta.crear(cliente.getId(), numeroCuenta, TipoCuenta.AHORROS,
                new BigDecimal("2000"), true);

        return cuentaRepository.saveAndFlush(cuentaMapper.toEntity(cuenta, cliente));

    }

}
