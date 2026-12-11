package com.gestorbancario.cuentas.infrastructure.exception;

import com.gestorbancario.cuentas.crosscutting.domain.common.ApiResponse;
import com.gestorbancario.cuentas.crosscutting.messages.ResponseMessage;
import com.gestorbancario.cuentas.domain.exception.ConflictException;
import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.exception.SaldoNoDisponibleException;
import com.gestorbancario.cuentas.domain.exception.MovimientoInvalidoException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

    }

    @Test
    void debeRetornarRespuestaExitosa() throws Exception {

        mockMvc.perform(get("/pruebas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("FOUND"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("Registro"))
                .andExpect(jsonPath("$.timestamp").exists());

    }

    @Test
    void debeRetornarRecursoNoEncontrado() throws Exception {

        mockMvc.perform(get("/pruebas/no-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("REGISTRO_NO_ENCONTRADO"))
                .andExpect(jsonPath("$.detail").value("Registro no encontrado"));

    }

    @Test
    void debeRetornarConflictoDeNegocio() throws Exception {

        mockMvc.perform(get("/pruebas/conflicto"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REGISTRO_DUPLICADO"));

    }

    @Test
    void debeOcultarElDetalleDeLaBaseDeDatos() throws Exception {

        mockMvc.perform(get("/pruebas/integridad"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICTO"))
                .andExpect(content().string(not(containsString("detalle reservado"))));

    }

    @Test
    void debeRetornarCamposInvalidos() throws Exception {

        mockMvc.perform(post("/pruebas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ERROR_VALIDACION"))
                .andExpect(jsonPath("$.errors[0].field").value("nombre"));

    }

    @Test
    void debeRechazarJsonInvalido() throws Exception {

        mockMvc.perform(post("/pruebas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("SOLICITUD_INVALIDA"));

    }

    @Test
    void debeConservarElEstadoDeMetodoNoPermitido() throws Exception {

        mockMvc.perform(post("/pruebas/no-encontrado"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405));

    }

    @Test
    void debeOcultarElDetalleDeErroresInternos() throws Exception {

        mockMvc.perform(get("/pruebas/error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("ERROR_INTERNO"))
                .andExpect(content().string(not(containsString("detalle reservado"))));

    }

    @Test
    void debeRetornarMensajeDeSaldoInsuficiente() throws Exception {

        mockMvc.perform(get("/pruebas/saldo"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("SALDO_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.detail").value("Saldo no disponible"));

    }

    @Test
    void debeRechazarMovimientoInvalido() throws Exception {

        mockMvc.perform(get("/pruebas/movimiento"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MOVIMIENTO_INVALIDO"));

    }

    @RestController
    static class TestController {

        @GetMapping("/pruebas")
        public ApiResponse<String> find() {
            return ApiResponse.success(ResponseMessage.FOUND, "Registro");
        }

        @PostMapping("/pruebas")
        public void create(@Valid @RequestBody Entrada entrada) {
        }

        @GetMapping("/pruebas/no-encontrado")
        public void notFound() {
            throw new NotFoundException("REGISTRO_NO_ENCONTRADO", "Registro no encontrado");
        }

        @GetMapping("/pruebas/conflicto")
        public void conflict() {
            throw new ConflictException("REGISTRO_DUPLICADO", "Registro duplicado");
        }

        @GetMapping("/pruebas/integridad")
        public void integrity() {
            throw new DataIntegrityViolationException("detalle reservado");
        }

        @GetMapping("/pruebas/error")
        public void error() {
            throw new IllegalStateException("detalle reservado");
        }

        @GetMapping("/pruebas/saldo")
        public void balance() {
            throw new SaldoNoDisponibleException();
        }

        @GetMapping("/pruebas/movimiento")
        public void movement() {
            throw new MovimientoInvalidoException();
        }

    }

    record Entrada(@NotBlank String nombre) {
    }

}
