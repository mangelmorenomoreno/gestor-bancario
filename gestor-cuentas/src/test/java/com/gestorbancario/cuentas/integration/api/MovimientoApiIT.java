package com.gestorbancario.cuentas.integration.api;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.entity.ClienteReferenciaEntity;
import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository.ClienteReferenciaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.repository.CuentaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.repository.MovimientoRepository;
import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.exception.SaldoNoDisponibleException;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.infrastructure.main.GestorCuentasApplication;
import com.gestorbancario.cuentas.modules.cuentas.usecase.ICuentaService;
import com.gestorbancario.cuentas.modules.cuentas.usecase.command.CuentaCommand;
import com.gestorbancario.cuentas.modules.movimientos.usecase.IMovimientoService;
import com.gestorbancario.cuentas.modules.movimientos.usecase.command.MovimientoCommand;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(classes = GestorCuentasApplication.class)
@AutoConfigureMockMvc
class MovimientoApiIT {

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
    private ObjectMapper mapper;

    @Autowired
    private ClienteReferenciaRepository clienteRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private ICuentaService cuentaService;

    @Autowired
    private IMovimientoService movimientoService;

    @ParameterizedTest
    @CsvSource({
            "478758, 2000, -575, 1425",
            "225487, 100, 600, 700",
            "495878, 0, 150, 150",
            "496825, 540, -540, 0"
    })
    void debeRegistrarLosMovimientosDelEnunciado(String numero, String inicial, String valor,
                                                String esperado) throws Exception {

        Long cuentaId = crearCuenta(numero, inicial);

        mockMvc.perform(post("/api/movimientos").header("Idempotency-Key", "operacion-" + numero)
                        .contentType(MediaType.APPLICATION_JSON).content(datos(numero, valor)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.saldo").value(Double.parseDouble(esperado)));

        assertThat(saldo(numero)).isEqualByComparingTo(esperado);
        assertThat(movimientoRepository.findByCuenta_IdOrderByFechaAscIdAsc(cuentaId)).hasSize(1);

    }

    @Test
    void debeRechazarRetiroSinSaldoSinCrearMovimiento() throws Exception {

        Long cuentaId = crearCuenta("900001", "100");

        mockMvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content(datos("900001", "-101")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Saldo no disponible"));

        assertThat(saldo("900001")).isEqualByComparingTo("100");
        assertThat(movimientoRepository.findByCuenta_IdOrderByFechaAscIdAsc(cuentaId)).isEmpty();

    }

    @Test
    void debeEvitarDuplicadosPorReintento() throws Exception {

        Long cuentaId = crearCuenta("900002", "100");

        Long id = registrar("900002", "-25", "retiro-unico");

        assertThat(registrar("900002", "-25", "retiro-unico")).isEqualTo(id);

        mockMvc.perform(post("/api/movimientos").header("Idempotency-Key", "retiro-unico")
                        .contentType(MediaType.APPLICATION_JSON).content(datos("900002", "-30")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("OPERACION_DUPLICADA"));

        assertThat(saldo("900002")).isEqualByComparingTo("75");
        assertThat(movimientoRepository.findByCuenta_IdOrderByFechaAscIdAsc(cuentaId)).hasSize(1);

    }

    @Test
    void debeConservarHistorialAlCorregirMovimiento() throws Exception {

        Long cuentaId = crearCuenta("900003", "2000");
        Long id = registrar("900003", "-500", "retiro-original");

        for (int i = 0; i < 2; i++) {

            mockMvc.perform(put("/api/movimientos/{id}", id).header("Idempotency-Key", "corregir-1")
                            .contentType(MediaType.APPLICATION_JSON).content("{\"valor\":-300}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.claseMovimiento").value("CORRECCION"))
                    .andExpect(jsonPath("$.data.saldo").value(1700));

        }

        var historial = movimientoRepository.findByCuenta_IdOrderByFechaAscIdAsc(cuentaId);

        assertThat(historial).hasSize(3);
        assertThat(historial).extracting(registro -> registro.getClaseMovimiento())
                .containsExactly(ClaseMovimiento.NORMAL, ClaseMovimiento.REVERSO, ClaseMovimiento.CORRECCION);
        assertThat(historial.getFirst().getValor()).isEqualByComparingTo("-500");
        assertThat(historial.get(1).getValor()).isEqualByComparingTo("500");
        assertThat(historial.get(2).getMovimientoOrigenId()).isEqualTo(id);
        assertThat(saldo("900003")).isEqualByComparingTo("1700");

    }

    @Test
    void debeRevertirCorreccionCompletaSiNoHaySaldo() throws Exception {

        Long cuentaId = crearCuenta("900004", "100");
        Long id = registrar("900004", "-50", "retiro-original");

        mockMvc.perform(put("/api/movimientos/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\":-150}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Saldo no disponible"));

        assertThat(saldo("900004")).isEqualByComparingTo("50");
        assertThat(movimientoRepository.findByCuenta_IdOrderByFechaAscIdAsc(cuentaId)).hasSize(1);

    }

    @Test
    void dosRetirosConcurrentesNoDebenGenerarSobregiro() throws Exception {

        Long cuentaId = crearCuenta("900005", "100");
        CountDownLatch inicio = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {

            var primero = executor.submit(() -> retirar(inicio, "concurrente-1"));
            var segundo = executor.submit(() -> retirar(inicio, "concurrente-2"));

            inicio.countDown();

            assertThat(primero.get(20, TimeUnit.SECONDS))
                    .isNotEqualTo(segundo.get(20, TimeUnit.SECONDS));

        }

        assertThat(saldo("900005")).isEqualByComparingTo("25");
        assertThat(movimientoRepository.findByCuenta_IdOrderByFechaAscIdAsc(cuentaId)).hasSize(1);

    }

    private boolean retirar(CountDownLatch inicio, String clave) throws InterruptedException {

        inicio.await();

        try {

            movimientoService.create(new MovimientoCommand("900005", null,
                    new BigDecimal("-75"), null, clave));

            return true;

        } catch (SaldoNoDisponibleException ex) {

            return false;

        }

    }

    private Long crearCuenta(String numero, String saldo) {

        long clienteId = Long.parseLong(numero);
        String codigo = "CLI-MOV-" + numero;

        clienteRepository.saveAndFlush(new ClienteReferenciaEntity(
                new ClienteReferencia(clienteId, codigo, "Cliente de prueba", true, 0)));

        return cuentaService.create(new CuentaCommand(numero, codigo, TipoCuenta.AHORROS,
                new BigDecimal(saldo), true)).cuenta().getId();

    }

    private Long registrar(String numero, String valor, String clave) throws Exception {

        var respuesta = mockMvc.perform(post("/api/movimientos").header("Idempotency-Key", clave)
                        .contentType(MediaType.APPLICATION_JSON).content(datos(numero, valor)))
                .andExpect(status().isCreated())
                .andReturn();

        return mapper.readTree(respuesta.getResponse().getContentAsString()).at("/data/id").asLong();

    }

    private BigDecimal saldo(String numero) {

        return cuentaRepository.findByNumeroCuenta(numero).orElseThrow().getSaldoDisponible();

    }

    private String datos(String numero, String valor) {

        return """
                {
                    "numeroCuenta": "%s",
                    "valor": %s
                }
                """.formatted(numero, valor);

    }

}
