package com.gestorbancario.cuentas.domain.model;

import java.time.LocalDate;
import java.util.List;

public record EstadoCuenta(String clienteId, String cliente, LocalDate fechaInicio,
                           LocalDate fechaFin, List<CuentaReporte> cuentas) {

    public EstadoCuenta {
        cuentas = List.copyOf(cuentas);
    }

}
