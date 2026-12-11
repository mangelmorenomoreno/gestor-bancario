package com.gestorbancario.clientes.domain.model;

import com.gestorbancario.clientes.domain.enums.Genero;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClienteTest {

    @Test
    void debeConservarLosDatosDePersona() {

        Cliente cliente = crearCliente(30);

        assertThat(cliente).isInstanceOf(Persona.class);
        assertThat(cliente.getNombre()).isEqualTo("Jose Lema");
        assertThat(cliente.getIdentificacion()).isEqualTo("1234567890");
        assertThat(cliente.getTelefono()).isEqualTo("098254785");
        assertThat(cliente.getClienteId()).isEqualTo("CLI-001");
        assertThat(cliente.isEstado()).isTrue();

    }

    @Test
    void debePermitirInactivarYActivarCliente() {

        Cliente cliente = crearCliente(30);

        cliente.inactivar();
        assertThat(cliente.isEstado()).isFalse();

        cliente.activar();
        assertThat(cliente.isEstado()).isTrue();

    }

    @Test
    void noDebeAceptarEdadNegativa() {

        assertThatThrownBy(() -> crearCliente(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La edad no puede ser negativa");

    }

    private Cliente crearCliente(int edad) {

        return new Cliente(null, "Jose Lema", Genero.MASCULINO, edad,
                "1234567890", "Otavalo sn y principal", "098254785",
                "CLI-001", "hash-de-prueba", true, 0);

    }

}
