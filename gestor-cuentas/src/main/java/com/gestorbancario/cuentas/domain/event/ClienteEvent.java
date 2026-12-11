package com.gestorbancario.cuentas.domain.event;

import com.gestorbancario.cuentas.domain.model.ClienteReferencia;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ClienteEvent(UUID eventId, String eventType, Integer schemaVersion,
                           Long aggregateVersion, Instant occurredAt, Long id,
                           String clienteId, String nombre, Boolean estado) {

    private static final Set<String> TIPOS = Set.of(
            "cliente.creado", "cliente.actualizado", "cliente.eliminado");

    public ClienteEvent {

        if (eventId == null || eventType == null || !TIPOS.contains(eventType)
                || schemaVersion == null || schemaVersion != 1
                || aggregateVersion == null || aggregateVersion < 0
                || occurredAt == null || estado == null) {

            throw new IllegalArgumentException("Evento de cliente inválido");

        }

        if ("cliente.eliminado".equals(eventType) && estado) {
            throw new IllegalArgumentException("Un cliente eliminado debe estar inactivo");
        }

        new ClienteReferencia(id, clienteId, nombre, estado, aggregateVersion);

    }

    public ClienteReferencia toReferencia() {

        return new ClienteReferencia(id, clienteId, nombre, estado, aggregateVersion);

    }

}
