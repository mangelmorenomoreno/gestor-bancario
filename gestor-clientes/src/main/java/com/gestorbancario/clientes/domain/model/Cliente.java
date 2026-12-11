package com.gestorbancario.clientes.domain.model;

import com.gestorbancario.clientes.domain.enums.Genero;

public class Cliente extends Persona {

    private final String clienteId;
    private final String claveHash;
    private final long version;

    private boolean estado;

    public Cliente(Long id, String nombre, Genero genero, int edad,
                   String identificacion, String direccion, String telefono,
                   String clienteId, String claveHash, boolean estado, long version) {

        super(id, nombre, genero, edad, identificacion, direccion, telefono);

        if (version < 0) {
            throw new IllegalArgumentException("La versión no puede ser negativa");
        }

        this.clienteId = validarTexto(clienteId, "clienteId", 40);
        this.claveHash = validarTexto(claveHash, "hash de contraseña", 100);
        this.estado = estado;
        this.version = version;

    }

    public void activar() {
        this.estado = true;
    }

    public void inactivar() {
        this.estado = false;
    }

    public String getClienteId() {
        return clienteId;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public long getVersion() {
        return version;
    }

    public boolean isEstado() {
        return estado;
    }

}
