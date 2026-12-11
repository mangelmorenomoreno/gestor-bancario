package com.gestorbancario.cuentas.crosscutting.persistence.movimiento.repository;

import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.entity.MovimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<MovimientoEntity, Long> {

    List<MovimientoEntity> findByCuenta_IdOrderByFechaAscIdAsc(Long cuentaId);

    List<MovimientoEntity> findByCuenta_IdAndFechaGreaterThanEqualAndFechaLessThanOrderByFechaAscIdAsc(
            Long cuentaId, Instant inicio, Instant fin);

}
