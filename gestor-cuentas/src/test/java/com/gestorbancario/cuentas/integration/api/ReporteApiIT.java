package com.gestorbancario.cuentas.integration.api;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.entity.ClienteReferenciaEntity;
import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository.ClienteReferenciaRepository;
import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.infrastructure.main.GestorCuentasApplication;
import com.gestorbancario.cuentas.modules.cuentas.usecase.ICuentaService;
import com.gestorbancario.cuentas.modules.cuentas.usecase.command.CuentaCommand;
import com.gestorbancario.cuentas.modules.movimientos.usecase.IMovimientoService;
import com.gestorbancario.cuentas.modules.movimientos.usecase.command.MovimientoCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(classes = GestorCuentasApplication.class)
@AutoConfigureMockMvc
class ReporteApiIT {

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
    private ClienteReferenciaRepository clientes;

    @Autowired
    private ICuentaService cuentaService;

    @Autowired
    private IMovimientoService movimientoService;

    @Test
    void debeGenerarElReporteDeMarianelaSinIncluirOtrosClientes() throws Exception {

        crearCliente(301L, "CLI-002", "Marianela Montalvo");
        crearCliente(302L, "CLI-001", "Jose Lema");

        crearCuenta("225487", "CLI-002", TipoCuenta.CORRIENTE, "100");
        crearCuenta("496825", "CLI-002", TipoCuenta.AHORROS, "540");
        crearCuenta("478758", "CLI-001", TipoCuenta.AHORROS, "2000");

        registrar("225487", "600", "2022-02-10T12:00:00Z", "deposito-225487");
        registrar("496825", "-540", "2022-02-08T12:00:00Z", "retiro-496825");
        registrar("478758", "-575", "2022-02-10T12:00:00Z", "retiro-478758");

        mockMvc.perform(get("/api/reportes").param("cliente", "CLI-002")
                        .param("fecha", "2022-02-08,2022-02-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cliente").value("Marianela Montalvo"))
                .andExpect(jsonPath("$.data.cuentas.length()").value(2))
                .andExpect(jsonPath("$.data.cuentas[0].numeroCuenta").value("225487"))
                .andExpect(jsonPath("$.data.cuentas[0].saldoInicial").value(100))
                .andExpect(jsonPath("$.data.cuentas[0].saldoFinPeriodo").value(700))
                .andExpect(jsonPath("$.data.cuentas[0].movimientos[0].valor").value(600))
                .andExpect(jsonPath("$.data.cuentas[1].numeroCuenta").value("496825"))
                .andExpect(jsonPath("$.data.cuentas[1].saldoFinPeriodo").value(0))
                .andExpect(jsonPath("$.data.cuentas[1].movimientos[0].valor").value(-540));

    }

    @Test
    void debeRespetarLimitesDelRangoYConservarSaldosHistoricos() throws Exception {

        crearCliente(303L, "CLI-303", "Cliente de prueba");
        crearCuenta("900301", "CLI-303", TipoCuenta.AHORROS, "100");
        crearCuenta("900302", "CLI-303", TipoCuenta.CORRIENTE, "540");

        registrar("900301", "25", "2022-02-08T04:59:59Z", "anterior-1");
        registrar("900301", "75", "2022-02-08T04:59:59Z", "anterior-2");
        registrar("900301", "100", "2022-02-08T05:00:00Z", "inicio");
        registrar("900301", "-50", "2022-02-11T04:59:59Z", "fin");
        registrar("900301", "200", "2022-02-11T05:00:00Z", "posterior");

        mockMvc.perform(get("/api/reportes").param("cliente", "CLI-303")
                        .param("fecha", "2022-02-08,2022-02-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cuentas.length()").value(2))
                .andExpect(jsonPath("$.data.cuentas[0].saldoInicioPeriodo").value(200))
                .andExpect(jsonPath("$.data.cuentas[0].saldoFinPeriodo").value(250))
                .andExpect(jsonPath("$.data.cuentas[0].saldoDisponible").value(450))
                .andExpect(jsonPath("$.data.cuentas[0].movimientos.length()").value(2))
                .andExpect(jsonPath("$.data.cuentas[0].movimientos[0].valor").value(100))
                .andExpect(jsonPath("$.data.cuentas[0].movimientos[1].valor").value(-50))
                .andExpect(jsonPath("$.data.cuentas[1].saldoInicioPeriodo").value(540))
                .andExpect(jsonPath("$.data.cuentas[1].saldoFinPeriodo").value(540))
                .andExpect(jsonPath("$.data.cuentas[1].movimientos").isEmpty());

    }

    @Test
    void debeRetornarReporteVacioParaClienteSinCuentas() throws Exception {

        crearCliente(304L, "CLI-304", "Cliente sin cuentas");

        mockMvc.perform(get("/api/reportes").param("cliente", "CLI-304")
                        .param("fecha", "2022-02-08,2022-02-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cuentas").isEmpty());

    }

    private void crearCliente(Long id, String codigo, String nombre) {

        clientes.saveAndFlush(new ClienteReferenciaEntity(
                new ClienteReferencia(id, codigo, nombre, true, 0)));

    }

    private void crearCuenta(String numero, String clienteId, TipoCuenta tipo, String saldo) {

        cuentaService.create(new CuentaCommand(numero, clienteId, tipo, new BigDecimal(saldo), true));

    }

    private void registrar(String numero, String valor, String fecha, String operacionId) {

        movimientoService.create(new MovimientoCommand(numero, null, new BigDecimal(valor),
                Instant.parse(fecha), operacionId));

    }

}
