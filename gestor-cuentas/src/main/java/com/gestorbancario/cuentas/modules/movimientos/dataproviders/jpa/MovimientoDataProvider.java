package com.gestorbancario.cuentas.modules.movimientos.dataproviders.jpa;

import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.repository.CuentaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.mapper.MovimientoMapper;
import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.repository.MovimientoRepository;
import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.domain.model.MovimientoDetalle;
import com.gestorbancario.cuentas.modules.movimientos.dataproviders.IMovimientoDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MovimientoDataProvider implements IMovimientoDataProvider {

    private final MovimientoRepository repository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoMapper mapper;

    @Override
    public MovimientoDetalle save(Movimiento movimiento) {

        var cuenta = cuentaRepository.getReferenceById(movimiento.getCuentaId());

        return mapper.toDetalle(repository.saveAndFlush(mapper.toEntity(movimiento, cuenta)));

    }

    @Override
    public Optional<Movimiento> findById(Long id) {

        return repository.findById(id).map(mapper::toDomain);

    }

    @Override
    public Optional<MovimientoDetalle> findDetalleById(Long id) {

        return repository.findById(id).map(mapper::toDetalle);

    }

    @Override
    public Optional<Movimiento> findByOperacion(Long cuentaId, String operacionId) {

        return repository.findByCuenta_IdAndOperacionId(cuentaId, operacionId).map(mapper::toDomain);

    }

    @Override
    public Optional<Instant> findUltimaFecha(Long cuentaId) {

        return repository.findFirstByCuenta_IdOrderByFechaDescIdDesc(cuentaId)
                .map(movimiento -> movimiento.getFecha());

    }

    @Override
    public boolean existeReverso(Long movimientoId) {

        return repository.existsByMovimientoOrigenIdAndClaseMovimiento(movimientoId, ClaseMovimiento.REVERSO);

    }

    @Override
    public List<MovimientoDetalle> findAll(String numeroCuenta, int page, int size) {

        var pageable = PageRequest.of(page, size, Sort.by("fecha", "id").descending());
        var movimientos = numeroCuenta == null
                ? repository.findAll(pageable)
                : repository.findByCuenta_NumeroCuenta(numeroCuenta, pageable);

        return movimientos.stream().map(mapper::toDetalle).toList();

    }

}
