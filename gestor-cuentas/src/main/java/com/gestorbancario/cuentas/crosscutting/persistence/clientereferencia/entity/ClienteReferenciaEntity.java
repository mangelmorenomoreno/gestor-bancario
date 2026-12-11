package com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.entity;

import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "cliente_referencia")
public class ClienteReferenciaEntity {

    @Id
    private Long id;

    @Column(name = "cliente_id", nullable = false, unique = true, length = 40)
    private String clienteId;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false)
    private boolean estado;

    @Column(nullable = false)
    private long version;

    public ClienteReferenciaEntity(ClienteReferencia cliente) {

        this.id = cliente.id();
        this.clienteId = cliente.clienteId();
        this.nombre = cliente.nombre();
        this.estado = cliente.estado();
        this.version = cliente.version();

    }

    public void actualizar(ClienteReferencia cliente) {

        if (!id.equals(cliente.id()) || !clienteId.equals(cliente.clienteId())) {
            throw new IllegalArgumentException("No se puede cambiar el identificador del cliente");
        }

        this.nombre = cliente.nombre();
        this.estado = cliente.estado();
        this.version = cliente.version();

    }

}
