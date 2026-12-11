package com.gestorbancario.cuentas.crosscutting.domain.response.reporte;

import java.time.LocalDate;
import java.util.List;

public record EstadoCuentaResponse(String clienteId, String cliente, LocalDate fechaInicio,
                                   LocalDate fechaFin, List<CuentaReporteResponse> cuentas) {
}
