package com.gestorbancario.cuentas.modules.reportes.api;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.model.CuentaReporte;
import com.gestorbancario.cuentas.domain.model.EstadoCuenta;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.infrastructure.exception.GlobalExceptionHandler;
import com.gestorbancario.cuentas.modules.reportes.mapper.ReporteApiMapper;
import com.gestorbancario.cuentas.modules.reportes.usecase.IReporteService;
import com.gestorbancario.cuentas.modules.reportes.usecase.query.ReporteQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReporteControllerTest {

    private final IReporteService service = mock(IReporteService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new ReporteController(service, new ReporteApiMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

    }

    @Test
    void debeRetornarEstadoDeCuenta() throws Exception {

        ReporteQuery query = new ReporteQuery("CLI-002", LocalDate.of(2022, 2, 8), LocalDate.of(2022, 2, 10));

        Movimiento movimiento = new Movimiento(1L, 1L, Instant.parse("2022-02-10T12:00:00Z"),
                TipoMovimiento.DEPOSITO, new BigDecimal("600"), new BigDecimal("700"));

        CuentaReporte cuenta = new CuentaReporte("225487", TipoCuenta.CORRIENTE, true,
                new BigDecimal("100"), new BigDecimal("100"), new BigDecimal("700"),
                new BigDecimal("700"), List.of(movimiento));

        when(service.consultar(query)).thenReturn(new EstadoCuenta("CLI-002", "Marianela Montalvo",
                query.fechaInicio(), query.fechaFin(), List.of(cuenta)));

        mockMvc.perform(get("/api/reportes").param("cliente", "CLI-002")
                        .param("fecha", "2022-02-08,2022-02-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("FOUND"))
                .andExpect(jsonPath("$.data.cliente").value("Marianela Montalvo"))
                .andExpect(jsonPath("$.data.cuentas[0].numeroCuenta").value("225487"))
                .andExpect(jsonPath("$.data.cuentas[0].saldoFinPeriodo").value(700))
                .andExpect(jsonPath("$.data.cuentas[0].movimientos[0].valor").value(600))
                .andExpect(jsonPath("$.data.cuentas[0].movimientos[0].saldoDisponible").value(700));

        verify(service).consultar(query);

    }

    @Test
    void debeRechazarFechaInvalida() throws Exception {

        mockMvc.perform(get("/api/reportes").param("cliente", "CLI-002")
                        .param("fecha", "2022-02-30,2022-03-01"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);

    }

    @Test
    void debeRequerirDosFechas() throws Exception {

        mockMvc.perform(get("/api/reportes").param("cliente", "CLI-002").param("fecha", "2022-02-08"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);

    }

    @Test
    void debeRequerirCliente() throws Exception {

        mockMvc.perform(get("/api/reportes").param("fecha", "2022-02-08,2022-02-10"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);

    }

    @Test
    void debeRetornarClienteNoEncontrado() throws Exception {

        when(service.consultar(any())).thenThrow(
                new NotFoundException("CLIENTE_NO_ENCONTRADO", "Cliente no encontrado"));

        mockMvc.perform(get("/api/reportes").param("cliente", "CLI-999")
                        .param("fecha", "2022-02-08,2022-02-10"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CLIENTE_NO_ENCONTRADO"));

    }

}
