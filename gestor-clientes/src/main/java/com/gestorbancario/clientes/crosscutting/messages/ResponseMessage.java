package com.gestorbancario.clientes.crosscutting.messages;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResponseMessage {

    CREATED("CREATED", "Registro creado"),
    UPDATED("UPDATED", "Registro actualizado"),
    FOUND("FOUND", "Consulta realizada"),
    DELETED("DELETED", "Registro eliminado");

    private final String code;
    private final String message;

}
