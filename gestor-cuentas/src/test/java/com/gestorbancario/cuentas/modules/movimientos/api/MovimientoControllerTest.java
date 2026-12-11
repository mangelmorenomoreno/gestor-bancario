package com.gestorbancario.cuentas.modules.movimientos.api;

import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.exception.SaldoNoDisponibleException;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.domain.model.MovimientoDetalle;
import com.gestorbancario.cuentas.infrastructure.exception.GlobalExceptionHandler;
import com.gestorbancario.cuentas.modules.movimientos.mapper.MovimientoApiMapper;
import com.gestorbancario.cuentas.modules.movimientos.usecase.IMovimientoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MovimientoControllerTest {

    private final IMovimientoService service = mock(IMovimientoService.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new MovimientoController(service, new MovimientoApiMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

    }

    @Test
    void debeRegistrarMovimiento() throws Exception {

        when(service.create(any())).thenReturn(detalle());

        mockMvc.perform(post("/api/movimientos")
                        .header("Idempotency-Key", "retiro-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/movimientos/10"))
                .andExpect(jsonPath("$.data.valor").value(-575))
                .andExpect(jsonPath("$.data.saldo").value(1425));

        verify(service).create(argThat(command -> "retiro-1".equals(command.operacionId())));

    }

    @Test
    void debeRetornarMensajeExactoDeSaldoInsuficiente() throws Exception {

        when(service.create(any())).thenThrow(new SaldoNoDisponibleException());

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Saldo no disponible"));

    }

    @Test
    void debeConsultarMovimiento() throws Exception {

        when(service.findById(10L)).thenReturn(detalle());

        mockMvc.perform(get("/api/movimientos/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.numeroCuenta").value("478758"));

    }

    @Test
    void debeListarMovimientosPorCuenta() throws Exception {

        when(service.findAll("478758", 0, 20)).thenReturn(List.of(detalle()));

        mockMvc.perform(get("/api/movimientos").param("numeroCuenta", "478758"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

    }

    @Test
    void debeActualizarMovimiento() throws Exception {

        when(service.update(eq(10L), any())).thenReturn(detalle());

        mockMvc.perform(put("/api/movimientos/10").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\":-300}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("UPDATED"));

    }

    @Test
    void debeValidarSolicitud() throws Exception {

        mockMvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ERROR_VALIDACION"));

        verifyNoInteractions(service);

    }

    private MovimientoDetalle detalle() {

        Movimiento movimiento = new Movimiento(10L, 1L, Instant.parse("2022-02-10T12:00:00Z"),
                TipoMovimiento.RETIRO, new BigDecimal("-575"), new BigDecimal("1425"),
                ClaseMovimiento.NORMAL, null, "retiro-1");

        return new MovimientoDetalle(movimiento, "478758");

    }

    private String datos() {

        return """
                {
                    "numeroCuenta": "478758",
                    "valor": -575,
                    "tipoMovimiento": "RETIRO",
                    "fecha": "2022-02-10T12:00:00Z"
                }
                """;

    }

}
