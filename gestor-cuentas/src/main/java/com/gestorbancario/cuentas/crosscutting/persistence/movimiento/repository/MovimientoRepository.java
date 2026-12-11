package com.gestorbancario.cuentas.crosscutting.persistence.movimiento.repository;

import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.entity.MovimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<MovimientoEntity, Long> {

    List<MovimientoEntity> findByCuenta_IdOrderByFechaAscIdAsc(Long cuentaId);

    @Query("""
            SELECT m FROM MovimientoEntity m
            WHERE m.cuenta.id = :cuentaId
              AND m.fecha >= :inicio AND m.fecha < :fin
            ORDER BY m.fecha, m.id
            """)
    List<MovimientoEntity> findByCuentaYFechas(
            @Param("cuentaId") Long cuentaId,
            @Param("inicio") Instant inicio,
            @Param("fin") Instant fin
    );

}
