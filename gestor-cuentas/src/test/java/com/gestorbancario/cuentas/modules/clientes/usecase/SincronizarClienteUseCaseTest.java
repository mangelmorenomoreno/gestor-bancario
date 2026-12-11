package com.gestorbancario.cuentas.modules.clientes.usecase;

import com.gestorbancario.cuentas.domain.event.ClienteEvent;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IClienteReferenciaDataProvider;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IInboxDataProvider;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.*;

class SincronizarClienteUseCaseTest {

    private final IInboxDataProvider inbox = mock(IInboxDataProvider.class);
    private final IClienteReferenciaDataProvider clientes = mock(IClienteReferenciaDataProvider.class);
    private final SincronizarClienteUseCase useCase = new SincronizarClienteUseCase(inbox, clientes);

    @Test
    void debeActualizarLaReferenciaCuandoElEventoEsNuevo() {

        ClienteEvent evento = evento();

        when(inbox.registrar(evento.eventId())).thenReturn(true);

        useCase.execute(evento);

        verify(clientes).actualizar(evento.toReferencia());

    }

    @Test
    void noDebeProcesarUnEventoDuplicado() {

        ClienteEvent evento = evento();

        when(inbox.registrar(evento.eventId())).thenReturn(false);

        useCase.execute(evento);

        verifyNoInteractions(clientes);

    }

    private ClienteEvent evento() {

        return new ClienteEvent(UUID.randomUUID(), "cliente.actualizado", 1, 2L,
                Instant.now(), 1L, "CLI-001", "Jose Lema", true);

    }

}
