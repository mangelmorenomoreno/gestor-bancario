package com.gestorbancario.clientes.crosscutting.domain.request.cliente;

import com.gestorbancario.clientes.domain.enums.Genero;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ClientePatchRequest(

        @Pattern(regexp = "[a-zA-Z0-9_-]{1,40}")
        String clienteId,

        @Size(min = 1, max = 120)
        String nombre,

        Genero genero,

        @PositiveOrZero
        Integer edad,

        @Size(min = 1, max = 30)
        String identificacion,

        @Size(min = 1, max = 200)
        String direccion,

        @Size(min = 1, max = 30)
        String telefono,

        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @Size(max = 72)
        String contrasena,

        Boolean estado

) {

    @Override
    public String toString() {
        return "ClientePatchRequest[datos omitidos]";
    }

}
