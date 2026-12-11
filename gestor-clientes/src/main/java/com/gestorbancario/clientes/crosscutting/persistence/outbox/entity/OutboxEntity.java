package com.gestorbancario.clientes.crosscutting.persistence.outbox.entity;

import com.gestorbancario.clientes.domain.event.ClienteEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "outbox")
public class OutboxEntity {

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "event_type", nullable = false, length = 30)
    private String eventType;

    @Column(name = "schema_version", nullable = false)
    private int schemaVersion;

    @Column(name = "aggregate_version", nullable = false)
    private long aggregateVersion;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "cliente_pk", nullable = false)
    private Long clientePk;

    @Column(name = "cliente_id", nullable = false, length = 40)
    private String clienteId;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false)
    private boolean estado;

    @Column(nullable = false)
    private int intentos;

    @Column(name = "proximo_intento", nullable = false)
    private Instant proximoIntento;

    @Column(name = "publicado_en")
    private Instant publicadoEn;

    public OutboxEntity(ClienteEvent event) {

        this.eventId = event.eventId();
        this.eventType = event.eventType();
        this.schemaVersion = event.schemaVersion();
        this.aggregateVersion = event.aggregateVersion();
        this.occurredAt = event.occurredAt();
        this.clientePk = event.id();
        this.clienteId = event.clienteId();
        this.nombre = event.nombre();
        this.estado = event.estado();
        this.proximoIntento = event.occurredAt();

    }

    public ClienteEvent toEvent() {

        return new ClienteEvent(eventId, eventType, schemaVersion, aggregateVersion,
                occurredAt, clientePk, clienteId, nombre, estado);

    }

    public void marcarPublicado(Instant fecha) {
        this.publicadoEn = fecha;
    }

    public void reintentar(Instant fecha) {

        this.intentos++;
        long espera = Math.min(300, 5L * (1L << Math.min(intentos - 1, 6)));
        this.proximoIntento = fecha.plusSeconds(espera);

    }

}
