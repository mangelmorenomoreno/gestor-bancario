package com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.mapper;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.entity.ClienteReferenciaEntity;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import org.springframework.stereotype.Component;

@Component
public class ClienteReferenciaMapper {

    public ClienteReferencia toDomain(ClienteReferenciaEntity entity) {

        return new ClienteReferencia(entity.getId(), entity.getClienteId(),
                entity.getNombre(), entity.isEstado(), entity.getVersion());

    }

    public ClienteReferenciaEntity toEntity(ClienteReferencia cliente) {
        return new ClienteReferenciaEntity(cliente);
    }

}
