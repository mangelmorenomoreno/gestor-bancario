package com.gestorbancario.clientes.crosscutting.messages;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorMessage {

    INVALID_REQUEST("SOLICITUD_INVALIDA", "La solicitud contiene datos inválidos"),
    VALIDATION_ERROR("ERROR_VALIDACION", "Revise los campos de la solicitud"),
    NOT_FOUND("RECURSO_NO_ENCONTRADO", "Recurso no encontrado"),
    CONFLICT("CONFLICTO", "La operación genera un conflicto con los datos existentes"),
    INTERNAL_ERROR("ERROR_INTERNO", "Ocurrió un error interno"),
    HTTP_ERROR("ERROR_HTTP", "No fue posible procesar la solicitud");

    private final String code;
    private final String message;

}
