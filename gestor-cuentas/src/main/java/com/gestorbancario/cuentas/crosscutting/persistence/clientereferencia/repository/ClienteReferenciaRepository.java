package com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.entity.ClienteReferenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteReferenciaRepository extends JpaRepository<ClienteReferenciaEntity, Long> {

    Optional<ClienteReferenciaEntity> findByClienteId(String clienteId);

}
