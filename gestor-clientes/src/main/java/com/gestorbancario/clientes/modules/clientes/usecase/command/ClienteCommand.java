package com.gestorbancario.clientes.modules.clientes.usecase.command;

import com.gestorbancario.clientes.domain.enums.Genero;

public record ClienteCommand(String clienteId, String nombre, Genero genero, Integer edad,
                             String identificacion, String direccion, String telefono,
                             String clave, Boolean estado) {

    @Override
    public String toString() {
        return "ClienteCommand[datos omitidos]";
    }

}
