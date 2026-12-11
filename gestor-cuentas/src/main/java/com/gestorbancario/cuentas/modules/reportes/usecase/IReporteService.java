package com.gestorbancario.cuentas.modules.reportes.usecase;

import com.gestorbancario.cuentas.domain.model.EstadoCuenta;
import com.gestorbancario.cuentas.modules.reportes.usecase.query.ReporteQuery;

public interface IReporteService {

    EstadoCuenta consultar(ReporteQuery query);

}
