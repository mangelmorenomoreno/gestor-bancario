package com.gestorbancario.clientes.crosscutting.persistence.cliente.entity;

import com.gestorbancario.clientes.crosscutting.persistence.persona.entity.PersonaEntity;
import com.gestorbancario.clientes.domain.enums.Genero;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "id")
public class ClienteEntity extends PersonaEntity {

    @Column(name = "cliente_id", nullable = false, unique = true, length = 40)
    private String clienteId;

    @Column(name = "clave_hash", nullable = false, length = 100)
    private String claveHash;

    @Column(nullable = false)
    private boolean estado;

    public ClienteEntity(String nombre, Genero genero, int edad, String identificacion,
                         String direccion, String telefono, String clienteId,
                         String claveHash, boolean estado) {

        super(nombre, genero, edad, identificacion, direccion, telefono);

        this.clienteId = clienteId;
        this.claveHash = claveHash;
        this.estado = estado;

    }

    public void actualizarEstado(boolean estado) {
        this.estado = estado;
    }

    public void actualizarClave(String claveHash) {
        this.claveHash = claveHash;
    }

}
