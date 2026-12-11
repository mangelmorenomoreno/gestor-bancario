package com.gestorbancario.clientes.modules.clientes.api;

import com.gestorbancario.clientes.domain.enums.Genero;
import com.gestorbancario.clientes.domain.exception.NotFoundException;
import com.gestorbancario.clientes.domain.model.Cliente;
import com.gestorbancario.clientes.infrastructure.exception.GlobalExceptionHandler;
import com.gestorbancario.clientes.modules.clientes.mapper.ClienteApiMapper;
import com.gestorbancario.clientes.modules.clientes.usecase.IClienteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ClienteControllerTest {

    private final IClienteService service = mock(IClienteService.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new ClienteController(service, new ClienteApiMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

    }

    @Test
    void debeCrearClienteSinExponerLaClave() throws Exception {

        when(service.create(any())).thenReturn(cliente(true));

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/clientes/CLI-001"))
                .andExpect(jsonPath("$.data.clienteId").value("CLI-001"))
                .andExpect(jsonPath("$.data.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.data.claveHash").doesNotExist())
                .andExpect(jsonPath("$.data.contrasena").doesNotExist());

        verify(service).create(argThat(command -> "1234".equals(command.clave())));

    }

    @Test
    void debeConsultarClientes() throws Exception {

        when(service.findAll(0, 20)).thenReturn(List.of(cliente(true)));

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].clienteId").value("CLI-001"));

    }

    @Test
    void debeConsultarClientePorCodigo() throws Exception {

        when(service.findByClienteId("CLI-001")).thenReturn(cliente(true));

        mockMvc.perform(get("/api/clientes/CLI-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.estado").value(true));

    }

    @Test
    void debeRetornar404CuandoNoExiste() throws Exception {

        when(service.findByClienteId("CLI-999")).thenThrow(
                new NotFoundException("CLIENTE_NO_ENCONTRADO", "Cliente no encontrado"));

        mockMvc.perform(get("/api/clientes/CLI-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CLIENTE_NO_ENCONTRADO"));

    }

    @Test
    void debeActualizarCliente() throws Exception {

        when(service.update(eq("CLI-001"), any())).thenReturn(cliente(true));

        mockMvc.perform(put("/api/clientes/CLI-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("UPDATED"));

    }

    @Test
    void debeActualizarEstado() throws Exception {

        when(service.patch(eq("CLI-001"), any())).thenReturn(cliente(false));

        mockMvc.perform(patch("/api/clientes/CLI-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.estado").value(false));

    }

    @Test
    void debeEliminarClienteDeFormaLogica() throws Exception {

        when(service.delete("CLI-001")).thenReturn(cliente(false));

        mockMvc.perform(delete("/api/clientes/CLI-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("DELETED"))
                .andExpect(jsonPath("$.data.estado").value(false));

    }

    @Test
    void debeValidarCamposObligatorios() throws Exception {

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ERROR_VALIDACION"));

        verifyNoInteractions(service);

    }

    private Cliente cliente(boolean estado) {

        return new Cliente(1L, "Jose Lema", Genero.MASCULINO, 30,
                "1234567890", "Otavalo sn y principal", "098254785",
                "CLI-001", "hash-reservado", estado, 0);

    }

    private String datos() {

        return """
                {
                    "clienteId": "CLI-001",
                    "nombre": "Jose Lema",
                    "genero": "MASCULINO",
                    "edad": 30,
                    "identificacion": "1234567890",
                    "direccion": "Otavalo sn y principal",
                    "telefono": "098254785",
                    "contrasena": "1234",
                    "estado": true
                }
                """;

    }

}
