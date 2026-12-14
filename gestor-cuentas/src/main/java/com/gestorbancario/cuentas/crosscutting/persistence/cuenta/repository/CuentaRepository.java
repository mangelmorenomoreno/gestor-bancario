package com.gestorbancario.cuentas.crosscutting.persistence.cuenta.repository;

import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.entity.CuentaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CuentaRepository extends JpaRepository<CuentaEntity, Long> {

    @EntityGraph(attributePaths = "cliente")
    Optional<CuentaEntity> findByNumeroCuenta(String numeroCuenta);

    @Override
    @EntityGraph(attributePaths = "cliente")
    Page<CuentaEntity> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "cliente")
    Page<CuentaEntity> findByCliente_ClienteId(String clienteId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CuentaEntity c WHERE c.numeroCuenta = :numeroCuenta")
    Optional<CuentaEntity> findByNumeroCuentaForUpdate(@Param("numeroCuenta") String numeroCuenta);

    boolean existsByNumeroCuenta(String numeroCuenta);

    List<CuentaEntity> findByCliente_Id(Long clienteId);

    List<CuentaEntity> findByCliente_IdOrderByNumeroCuentaAsc(Long clienteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CuentaEntity c WHERE c.id = :id")
    Optional<CuentaEntity> findByIdForUpdate(@Param("id") Long id);

}
