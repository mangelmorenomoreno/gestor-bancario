package com.gestorbancario.clientes.crosscutting.persistence.outbox.repository;

import com.gestorbancario.clientes.crosscutting.persistence.outbox.entity.OutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OutboxRepository extends JpaRepository<OutboxEntity, UUID> {

    @Query(value = """
            SELECT * FROM outbox
            WHERE publicado_en IS NULL AND proximo_intento <= CURRENT_TIMESTAMP
            ORDER BY proximo_intento, occurred_at, event_id
            LIMIT 1 FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<OutboxEntity> findPendiente();

}
