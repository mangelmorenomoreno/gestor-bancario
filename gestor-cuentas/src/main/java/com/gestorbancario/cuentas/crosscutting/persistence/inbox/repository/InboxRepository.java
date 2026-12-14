package com.gestorbancario.cuentas.crosscutting.persistence.inbox.repository;

import com.gestorbancario.cuentas.crosscutting.persistence.inbox.entity.InboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface InboxRepository extends JpaRepository<InboxEntity, UUID> {

    @Modifying
    @Query(value = """
            INSERT INTO inbox (event_id, procesado_en)
            VALUES (:eventId, CURRENT_TIMESTAMP)
            ON CONFLICT (event_id) DO NOTHING
            """, nativeQuery = true)
    int registrar(@Param("eventId") UUID eventId);

}
