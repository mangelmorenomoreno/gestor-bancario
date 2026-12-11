package com.gestorbancario.cuentas.modules.cuentas.api;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.exception.ConflictException;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.CuentaDetalle;
import com.gestorbancario.cuentas.infrastructure.exception.GlobalExceptionHandler;
import com.gestorbancario.cuentas.modules.cuentas.mapper.CuentaApiMapper;
import com.gestorbancario.cuentas.modules.cuentas.usecase.ICuentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CuentaControllerTest {

    private final ICuentaService service = mock(ICuentaService.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new CuentaController(service, new CuentaApiMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

    }

    @Test
    void debeCrearCuenta() throws Exception {

        when(service.create(any())).thenReturn(detalle(true));

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/cuentas/478758"))
                .andExpect(jsonPath("$.data.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.data.clienteId").value("CLI-001"))
                .andExpect(jsonPath("$.data.saldoDisponible").value(2000));

    }

    @Test
    void debeConsultarCuenta() throws Exception {

        when(service.findByNumeroCuenta("478758")).thenReturn(detalle(true));

        mockMvc.perform(get("/api/cuentas/478758"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cliente").value("Jose Lema"));

    }

    @Test
    void debeListarCuentasPorCliente() throws Exception {

        when(service.findAll("CLI-001", 0, 20)).thenReturn(List.of(detalle(true)));

        mockMvc.perform(get("/api/cuentas").param("clienteId", "CLI-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].numeroCuenta").value("478758"));

    }

    @Test
    void debeActualizarCuenta() throws Exception {

        when(service.update(eq("478758"), any())).thenReturn(detalle(false));

        mockMvc.perform(put("/api/cuentas/478758")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipoCuenta\":\"AHORROS\",\"estado\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.estado").value(false));

    }

    @Test
    void debeActualizarEstadoParcialmente() throws Exception {

        when(service.patch(eq("478758"), any())).thenReturn(detalle(false));

        mockMvc.perform(patch("/api/cuentas/478758")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("UPDATED"));

    }

    @Test
    void debeValidarCamposObligatorios() throws Exception {

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ERROR_VALIDACION"));

        verifyNoInteractions(service);

    }

    @Test
    void debeRechazarImportesConMasDeDosDecimales() throws Exception {

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos().replace("2000", "0.001")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ERROR_VALIDACION"));

        verifyNoInteractions(service);

    }

    @Test
    void debeInformarConflictoDeSincronizacion() throws Exception {

        when(service.create(any())).thenThrow(new ConflictException("CLIENTE_NO_SINCRONIZADO",
                "El cliente no está disponible en el servicio de cuentas"));

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CLIENTE_NO_SINCRONIZADO"));

    }

    private CuentaDetalle detalle(boolean estado) {

        Cuenta cuenta = new Cuenta(1L, 1L, "478758", TipoCuenta.AHORROS,
                new BigDecimal("2000"), new BigDecimal("2000"), estado);

        return new CuentaDetalle(cuenta, new ClienteReferencia(1L, "CLI-001", "Jose Lema", true, 0));

    }

    private String datos() {

        return """
                {
                    "numeroCuenta": "478758",
                    "clienteId": "CLI-001",
                    "tipoCuenta": "AHORROS",
                    "saldoInicial": 2000,
                    "estado": true
                }
                """;

    }

}
