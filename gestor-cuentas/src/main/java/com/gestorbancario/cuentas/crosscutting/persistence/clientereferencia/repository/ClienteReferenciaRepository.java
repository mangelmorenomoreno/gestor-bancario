package com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.entity.ClienteReferenciaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteReferenciaRepository extends JpaRepository<ClienteReferenciaEntity, Long> {

    Optional<ClienteReferenciaEntity> findByClienteId(String clienteId);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT c FROM ClienteReferenciaEntity c WHERE c.clienteId = :clienteId")
    Optional<ClienteReferenciaEntity> findByClienteIdForRead(@Param("clienteId") String clienteId);

    @Modifying
    @Query(value = """
            INSERT INTO cliente_referencia (id, cliente_id, nombre, estado, version)
            VALUES (:id, :clienteId, :nombre, :estado, :version)
            ON CONFLICT (id) DO UPDATE
            SET nombre = EXCLUDED.nombre,
                estado = EXCLUDED.estado,
                version = EXCLUDED.version
            WHERE cliente_referencia.version < EXCLUDED.version
              AND cliente_referencia.cliente_id = EXCLUDED.cliente_id
            """, nativeQuery = true)
    int actualizarReferencia(@Param("id") Long id,
                             @Param("clienteId") String clienteId,
                             @Param("nombre") String nombre,
                             @Param("estado") boolean estado,
                             @Param("version") long version);

}
