package com.gestorbancario.cuentas.modules.clientes.dataproviders.jpa;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.mapper.ClienteReferenciaMapper;
import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository.ClienteReferenciaRepository;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import com.gestorbancario.cuentas.modules.clientes.dataproviders.IClienteReferenciaDataProvider;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ClienteReferenciaDataProvider implements IClienteReferenciaDataProvider {

    private final ClienteReferenciaRepository repository;
    private final ClienteReferenciaMapper mapper;
    private final EntityManager entityManager;

    @Override
    public Optional<ClienteReferencia> findByClienteId(String clienteId) {

        return repository.findByClienteId(clienteId).map(mapper::toDomain);

    }

    @Override
    public Optional<ClienteReferencia> findByClienteIdForRead(String clienteId) {

        return repository.findByClienteIdForRead(clienteId).map(entity -> {

            entityManager.refresh(entity, LockModeType.PESSIMISTIC_READ);

            return mapper.toDomain(entity);

        });

    }

    @Override
    public void actualizar(ClienteReferencia cliente) {

        int actualizados = repository.actualizarReferencia(cliente.id(), cliente.clienteId(),
                cliente.nombre(), cliente.estado(), cliente.version());

        if (actualizados == 0) {

            var actual = repository.findById(cliente.id()).orElseThrow();

            if (!actual.getClienteId().equals(cliente.clienteId())) {
                throw new IllegalArgumentException("El código de cliente no corresponde a su identificador");
            }

        }

    }

}
