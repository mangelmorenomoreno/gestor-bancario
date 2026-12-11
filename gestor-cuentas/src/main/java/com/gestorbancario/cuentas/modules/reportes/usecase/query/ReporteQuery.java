package com.gestorbancario.cuentas.modules.reportes.usecase.query;

import java.time.LocalDate;

public record ReporteQuery(String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
}
