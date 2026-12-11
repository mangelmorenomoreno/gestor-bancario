package com.gestorbancario.cuentas.crosscutting.domain.common;

import com.gestorbancario.cuentas.crosscutting.messages.ResponseMessage;

import java.time.Instant;

public record ApiResponse<T>(String code, String message, boolean success,
                             T data, Instant timestamp) {

    public static <T> ApiResponse<T> success(ResponseMessage message, T data) {

        return new ApiResponse<>(message.getCode(), message.getMessage(), true, data, Instant.now());

    }

}
