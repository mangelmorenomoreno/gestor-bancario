package com.gestorbancario.cuentas.modules.reportes.mapper;

import com.gestorbancario.cuentas.crosscutting.domain.response.reporte.CuentaReporteResponse;
import com.gestorbancario.cuentas.crosscutting.domain.response.reporte.EstadoCuentaResponse;
import com.gestorbancario.cuentas.crosscutting.domain.response.reporte.MovimientoReporteResponse;
import com.gestorbancario.cuentas.domain.model.CuentaReporte;
import com.gestorbancario.cuentas.domain.model.EstadoCuenta;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.modules.reportes.usecase.query.ReporteQuery;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
public class ReporteApiMapper {

    public ReporteQuery toQuery(String cliente, String fecha) {

        String[] rango = fecha.split(",", -1);

        if (rango.length != 2) {
            throw new IllegalArgumentException("Se requieren dos fechas separadas por coma");
        }

        try {

            LocalDate inicio = LocalDate.parse(rango[0].strip());
            LocalDate fin = LocalDate.parse(rango[1].strip());

            return new ReporteQuery(cliente, inicio, fin);

        } catch (DateTimeParseException ex) {

            throw new IllegalArgumentException("Las fechas deben tener formato yyyy-MM-dd", ex);

        }

    }

    public EstadoCuentaResponse toResponse(EstadoCuenta reporte) {

        return new EstadoCuentaResponse(reporte.clienteId(), reporte.cliente(),
                reporte.fechaInicio(), reporte.fechaFin(),
                reporte.cuentas().stream().map(this::toCuenta).toList());

    }

    private CuentaReporteResponse toCuenta(CuentaReporte cuenta) {

        return new CuentaReporteResponse(cuenta.numeroCuenta(), cuenta.tipoCuenta(), cuenta.estado(),
                cuenta.saldoInicial(), cuenta.saldoInicioPeriodo(), cuenta.saldoFinPeriodo(),
                cuenta.saldoDisponible(), cuenta.movimientos().stream().map(this::toMovimiento).toList());

    }

    private MovimientoReporteResponse toMovimiento(Movimiento movimiento) {

        return new MovimientoReporteResponse(movimiento.getId(), movimiento.getFecha(),
                movimiento.getTipoMovimiento(), movimiento.getValor(), movimiento.getSaldo(),
                movimiento.getClaseMovimiento(), movimiento.getMovimientoOrigenId());

    }

}
