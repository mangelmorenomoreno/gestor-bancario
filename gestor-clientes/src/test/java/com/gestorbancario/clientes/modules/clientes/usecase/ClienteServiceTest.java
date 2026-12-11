package com.gestorbancario.clientes.modules.clientes.usecase;

import com.gestorbancario.clientes.domain.enums.Genero;
import com.gestorbancario.clientes.domain.exception.ConflictException;
import com.gestorbancario.clientes.domain.exception.NotFoundException;
import com.gestorbancario.clientes.domain.model.Cliente;
import com.gestorbancario.clientes.modules.clientes.dataproviders.IClaveDataProvider;
import com.gestorbancario.clientes.modules.clientes.dataproviders.IClienteDataProvider;
import com.gestorbancario.clientes.modules.clientes.dataproviders.IEventoClienteDataProvider;
import com.gestorbancario.clientes.domain.event.TipoEventoCliente;
import com.gestorbancario.clientes.modules.clientes.usecase.command.ClienteCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private IClienteDataProvider clienteDataProvider;

    @Mock
    private IClaveDataProvider claveDataProvider;

    @Mock
    private IEventoClienteDataProvider eventoDataProvider;

    @InjectMocks
    private ClienteService service;

    @Test
    void debeCrearClienteConClaveProtegida() {

        when(claveDataProvider.encode("1234")).thenReturn("hash-clave");
        when(clienteDataProvider.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente cliente = service.create(command("CLI-001", "1234567890", "1234"));

        assertThat(cliente.getClienteId()).isEqualTo("CLI-001");
        assertThat(cliente.getClaveHash()).isEqualTo("hash-clave");
        assertThat(cliente.getNombre()).isEqualTo("Jose Lema");
        assertThat(cliente.isEstado()).isTrue();
        verify(eventoDataProvider).registrar(cliente, TipoEventoCliente.CREADO);

    }

    @Test
    void debeGenerarIdentificadorCuandoNoSeEnvia() {

        when(claveDataProvider.encode("1234")).thenReturn("hash-clave");
        when(clienteDataProvider.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente cliente = service.create(command(null, "1234567890", "1234"));

        assertThat(cliente.getClienteId()).matches("[a-f0-9-]{36}");

    }

    @Test
    void noDebeCrearClienteSinClave() {

        assertThatThrownBy(() -> service.create(command("CLI-001", "1234567890", null)))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(clienteDataProvider, claveDataProvider);

    }

    @Test
    void noDebeCrearClienteDuplicado() {

        when(clienteDataProvider.findByClienteId("CLI-001")).thenReturn(Optional.of(cliente()));

        assertThatThrownBy(() -> service.create(command("CLI-001", "1234567890", "1234")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("El cliente ya existe");

        verify(clienteDataProvider, never()).save(any());

    }

    @Test
    void noDebeRepetirIdentificacion() {

        when(claveDataProvider.encode("1234")).thenReturn("hash-clave");
        when(clienteDataProvider.findByIdentificacion("1234567890")).thenReturn(Optional.of(cliente()));

        assertThatThrownBy(() -> service.create(command("CLI-002", "1234567890", "1234")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("La identificación ya está registrada");

        verify(clienteDataProvider, never()).save(any());

    }

    @Test
    void debeConsultarCliente() {

        when(clienteDataProvider.findByClienteId("CLI-001")).thenReturn(Optional.of(cliente()));

        assertThat(service.findByClienteId("CLI-001").getId()).isEqualTo(1L);

    }

    @Test
    void debeInformarClienteNoEncontrado() {

        assertThatThrownBy(() -> service.findByClienteId("CLI-999"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Cliente no encontrado");

    }

    @Test
    void debeConsultarClientesPaginados() {

        when(clienteDataProvider.findAll(0, 20)).thenReturn(List.of(cliente()));

        assertThat(service.findAll(0, 20)).hasSize(1);

        assertThatThrownBy(() -> service.findAll(0, 101))
                .isInstanceOf(IllegalArgumentException.class);

    }

    @Test
    void debeActualizarDatosSinCambiarClaveSiNoSeEnvia() {

        when(clienteDataProvider.findByClienteIdForUpdate("CLI-001")).thenReturn(Optional.of(cliente()));
        when(clienteDataProvider.findByIdentificacion("1234567890")).thenReturn(Optional.of(cliente()));
        when(clienteDataProvider.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ClienteCommand datos = new ClienteCommand(null, "Jose Lema", Genero.MASCULINO, 31,
                "1234567890", "Nueva dirección", "098254785", null, true);

        Cliente actualizado = service.update("CLI-001", datos);

        assertThat(actualizado.getEdad()).isEqualTo(31);
        assertThat(actualizado.getDireccion()).isEqualTo("Nueva dirección");
        assertThat(actualizado.getClaveHash()).isEqualTo("hash-anterior");

        verifyNoInteractions(claveDataProvider);

    }

    @Test
    void debeActualizarSoloLosCamposEnviados() {

        when(clienteDataProvider.findByClienteIdForUpdate("CLI-001")).thenReturn(Optional.of(cliente()));
        when(clienteDataProvider.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(claveDataProvider.encode("5678")).thenReturn("hash-nuevo");

        ClienteCommand cambios = new ClienteCommand(null, null, null, null, null,
                null, "098111111", "5678", null);

        Cliente actualizado = service.patch("CLI-001", cambios);

        assertThat(actualizado.getTelefono()).isEqualTo("098111111");
        assertThat(actualizado.getNombre()).isEqualTo("Jose Lema");
        assertThat(actualizado.getClaveHash()).isEqualTo("hash-nuevo");

    }

    @Test
    void noDebeCambiarCodigoDeCliente() {

        when(clienteDataProvider.findByClienteIdForUpdate("CLI-001")).thenReturn(Optional.of(cliente()));

        ClienteCommand cambios = new ClienteCommand("CLI-002", null, null, null,
                null, null, null, null, null);

        assertThatThrownBy(() -> service.patch("CLI-001", cambios))
                .isInstanceOf(IllegalArgumentException.class);

        verify(clienteDataProvider, never()).save(any());

    }

    @Test
    void debeInactivarClienteSinEliminarSuInformacion() {

        when(clienteDataProvider.findByClienteIdForUpdate("CLI-001")).thenReturn(Optional.of(cliente()));
        when(clienteDataProvider.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente eliminado = service.delete("CLI-001");

        assertThat(eliminado.isEstado()).isFalse();
        assertThat(eliminado.getId()).isEqualTo(1L);
        assertThat(eliminado.getNombre()).isEqualTo("Jose Lema");
        verify(eventoDataProvider).registrar(eliminado, TipoEventoCliente.ELIMINADO);

    }

    private ClienteCommand command(String clienteId, String identificacion, String clave) {

        return new ClienteCommand(clienteId, "Jose Lema", Genero.MASCULINO, 30,
                identificacion, "Otavalo sn y principal", "098254785", clave, true);

    }

    private Cliente cliente() {

        return new Cliente(1L, "Jose Lema", Genero.MASCULINO, 30,
                "1234567890", "Otavalo sn y principal", "098254785",
                "CLI-001", "hash-anterior", true, 0);

    }

}
