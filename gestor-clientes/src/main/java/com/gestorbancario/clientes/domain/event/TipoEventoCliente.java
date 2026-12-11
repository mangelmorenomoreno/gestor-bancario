package com.gestorbancario.clientes.domain.event;

public enum TipoEventoCliente {

    CREADO("cliente.creado"),
    ACTUALIZADO("cliente.actualizado"),
    ELIMINADO("cliente.eliminado");

    private final String routingKey;

    TipoEventoCliente(String routingKey) {
        this.routingKey = routingKey;
    }

    public String getRoutingKey() {
        return routingKey;
    }

}
