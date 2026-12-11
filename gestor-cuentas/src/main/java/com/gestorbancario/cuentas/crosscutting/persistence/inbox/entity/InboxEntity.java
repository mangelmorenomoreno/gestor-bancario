package com.gestorbancario.cuentas.crosscutting.persistence.inbox.entity;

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
@Table(name = "inbox")
public class InboxEntity {

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "procesado_en", nullable = false)
    private Instant procesadoEn;

}
