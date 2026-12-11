package com.gestorbancario.clientes.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "gestor.outbox.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxJob {

    private final OutboxPublisher publisher;

    @Scheduled(fixedDelayString = "${gestor.outbox.delay-ms:1000}")
    public void publicar() {

        for (int i = 0; i < 20; i++) {

            if (Thread.currentThread().isInterrupted() || !publisher.publicarPendiente()) {
                break;
            }

        }

    }

}
