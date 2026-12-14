package com.gestorbancario.cuentas.modules.reportes.dataproviders.jpa;

import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.mapper.CuentaMapper;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.repository.CuentaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.mapper.MovimientoMapper;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.repository.MovimientoRepository;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.modules.reportes.dataproviders.IReporteDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ReporteDataProvider implements IReporteDataProvider {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final CuentaMapper cuentaMapper;
    private final MovimientoMapper movimientoMapper;

    @Override
    public List<Cuenta> findCuentas(Long clienteId) {

        return cuentaRepository.findByCliente_IdOrderByNumeroCuentaAsc(clienteId)
                .stream().map(cuentaMapper::toDomain).toList();

    }

    @Override
    public List<Movimiento> findSaldosAnteriores(Long clienteId, Instant inicio) {

        return movimientoRepository.findSaldosAnteriores(clienteId, inicio)
                .stream().map(movimientoMapper::toDomain).toList();

    }

    @Override
    public List<Movimiento> findMovimientos(Long clienteId, Instant inicio, Instant fin) {

        return movimientoRepository.findByClienteYFechas(clienteId, inicio, fin)
                .stream().map(movimientoMapper::toDomain).toList();

    }

}
