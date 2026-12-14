package com.gestorbancario.clientes.crosscutting.persistence.cliente.repository;

import com.gestorbancario.clientes.crosscutting.persistence.cliente.entity.ClienteEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {

    Optional<ClienteEntity> findByClienteId(String clienteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM ClienteEntity c WHERE c.clienteId = :clienteId")
    Optional<ClienteEntity> findByClienteIdForUpdate(@Param("clienteId") String clienteId);

    Optional<ClienteEntity> findByIdentificacion(String identificacion);

    boolean existsByClienteId(String clienteId);

    boolean existsByIdentificacion(String identificacion);

}
