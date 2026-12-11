package com.gestorbancario.clientes.crosscutting.domain.request.cliente;

import com.gestorbancario.clientes.domain.enums.Genero;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ClienteRequest(

        @Pattern(regexp = "[a-zA-Z0-9_-]{1,40}")
        String clienteId,

        @NotBlank
        @Size(max = 120)
        String nombre,

        @NotNull
        Genero genero,

        @NotNull
        @PositiveOrZero
        Integer edad,

        @NotBlank
        @Size(max = 30)
        String identificacion,

        @NotBlank
        @Size(max = 200)
        String direccion,

        @NotBlank
        @Size(max = 30)
        String telefono,

        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @Size(max = 72)
        String contrasena,

        @NotNull
        Boolean estado

) {

    @Override
    public String toString() {
        return "ClienteRequest[datos omitidos]";
    }

}
