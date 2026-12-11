package com.gestorbancario.clientes.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ClienteEvent(UUID eventId, String eventType, int schemaVersion,
                           long aggregateVersion, Instant occurredAt, Long id,
                           String clienteId, String nombre, boolean estado) {
}
