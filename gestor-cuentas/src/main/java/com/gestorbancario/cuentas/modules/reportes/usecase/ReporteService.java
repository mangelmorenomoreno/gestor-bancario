package com.gestorbancario.cuentas.modules.reportes.usecase;

import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.CuentaReporte;
import com.gestorbancario.cuentas.domain.model.EstadoCuenta;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IClienteReferenciaDataProvider;
import com.gestorbancario.cuentas.modules.reportes.dataproviders.IReporteDataProvider;
import com.gestorbancario.cuentas.modules.reportes.usecase.query.ReporteQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class ReporteService implements IReporteService {

    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");

    private final IClienteReferenciaDataProvider clienteDataProvider;
    private final IReporteDataProvider reporteDataProvider;

    @Override
    public EstadoCuenta consultar(ReporteQuery query) {

        validar(query);

        ClienteReferencia cliente = clienteDataProvider.findByClienteId(query.clienteId())
                .orElseThrow(() -> new NotFoundException("CLIENTE_NO_ENCONTRADO", "Cliente no encontrado"));

        Instant inicio = query.fechaInicio().atStartOfDay(ZONA_HORARIA).toInstant();
        Instant fin = query.fechaFin().plusDays(1).atStartOfDay(ZONA_HORARIA).toInstant();

        List<Cuenta> cuentas = reporteDataProvider.findCuentas(cliente.id());

        if (cuentas.isEmpty()) {
            return new EstadoCuenta(cliente.clienteId(), cliente.nombre(),
                    query.fechaInicio(), query.fechaFin(), List.of());
        }

        Map<Long, Movimiento> saldosAnteriores = reporteDataProvider.findSaldosAnteriores(cliente.id(), inicio)
                .stream()
                .collect(Collectors.toMap(Movimiento::getCuentaId, Function.identity()));

        Map<Long, List<Movimiento>> movimientos = reporteDataProvider.findMovimientos(cliente.id(), inicio, fin)
                .stream()
                .collect(Collectors.groupingBy(Movimiento::getCuentaId));

        List<CuentaReporte> detalle = cuentas.stream()
                .map(cuenta -> generarDetalle(cuenta, saldosAnteriores.get(cuenta.getId()),
                        movimientos.getOrDefault(cuenta.getId(), List.of())))
                .toList();

        return new EstadoCuenta(cliente.clienteId(), cliente.nombre(),
                query.fechaInicio(), query.fechaFin(), detalle);

    }

    private CuentaReporte generarDetalle(Cuenta cuenta, Movimiento anterior, List<Movimiento> movimientos) {

        BigDecimal saldoInicio = anterior == null ? cuenta.getSaldoInicial() : anterior.getSaldo();
        BigDecimal saldoFin = movimientos.isEmpty() ? saldoInicio : movimientos.getLast().getSaldo();

        return new CuentaReporte(cuenta.getNumeroCuenta(), cuenta.getTipoCuenta(), cuenta.isEstado(),
                cuenta.getSaldoInicial(), saldoInicio, saldoFin, cuenta.getSaldoDisponible(), movimientos);

    }

    private void validar(ReporteQuery query) {

        if (query.clienteId() == null || !query.clienteId().matches("[a-zA-Z0-9_-]{1,40}")
                || query.fechaInicio() == null || query.fechaFin() == null
                || query.fechaInicio().isAfter(query.fechaFin())
                || query.fechaInicio().getYear() < 1 || query.fechaFin().getYear() > 9999) {

            throw new IllegalArgumentException("Cliente o rango de fechas inválido");

        }

    }

}
