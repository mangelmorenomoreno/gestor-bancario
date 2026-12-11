package com.gestorbancario.cuentas.domain.model;

public record ClienteReferencia(Long id, String clienteId, String nombre,
                                boolean estado, long version) {

    public ClienteReferencia {

        if (id == null || id <= 0 || clienteId == null || clienteId.isBlank()
                || clienteId.length() > 40 || nombre == null || nombre.isBlank()
                || nombre.length() > 120 || version < 0) {

            throw new IllegalArgumentException("Referencia de cliente inválida");

        }

    }

}
