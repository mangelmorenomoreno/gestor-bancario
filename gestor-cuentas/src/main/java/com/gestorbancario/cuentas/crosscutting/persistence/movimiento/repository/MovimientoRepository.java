package com.gestorbancario.cuentas.crosscutting.persistence.movimiento.repository;

import com.gestorbancario.cuentas.crosscutting.persistence.movimiento.entity.MovimientoEntity;
import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface MovimientoRepository extends JpaRepository<MovimientoEntity, Long> {

    Optional<MovimientoEntity> findByCuenta_IdAndOperacionId(Long cuentaId, String operacionId);

    Optional<MovimientoEntity> findFirstByCuenta_IdOrderByFechaDescIdDesc(Long cuentaId);

    boolean existsByMovimientoOrigenIdAndClaseMovimiento(Long movimientoOrigenId, ClaseMovimiento claseMovimiento);

    @Override
    @EntityGraph(attributePaths = "cuenta")
    Page<MovimientoEntity> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "cuenta")
    Page<MovimientoEntity> findByCuenta_NumeroCuenta(String numeroCuenta, Pageable pageable);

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

    @Query(value = """
            SELECT DISTINCT ON (m.cuenta_id) m.*
            FROM movimiento m
            JOIN cuenta c ON c.id = m.cuenta_id
            WHERE c.cliente_id = :clienteId AND m.fecha < :inicio
            ORDER BY m.cuenta_id, m.fecha DESC, m.id DESC
            """, nativeQuery = true)
    List<MovimientoEntity> findSaldosAnteriores(@Param("clienteId") Long clienteId,
                                               @Param("inicio") Instant inicio);

    @Query("""
            SELECT m FROM MovimientoEntity m
            WHERE m.cuenta.cliente.id = :clienteId
              AND m.fecha >= :inicio AND m.fecha < :fin
            ORDER BY m.cuenta.id, m.fecha, m.id
            """)
    List<MovimientoEntity> findByClienteYFechas(@Param("clienteId") Long clienteId,
                                              @Param("inicio") Instant inicio,
                                              @Param("fin") Instant fin);

}
