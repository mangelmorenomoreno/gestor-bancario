package com.gestorbancario.clientes.crosscutting.domain.response.cliente;

import com.gestorbancario.clientes.domain.enums.Genero;

public record ClienteResponse(Long id, String clienteId, String nombre, Genero genero,
                              int edad, String identificacion, String direccion,
                              String telefono, boolean estado) {
}
