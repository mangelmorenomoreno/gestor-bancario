package com.gestorbancario.clientes.modules.clientes.dataproviders.jpa;

import com.gestorbancario.clientes.crosscutting.persistence.cliente.entity.ClienteEntity;
import com.gestorbancario.clientes.crosscutting.persistence.cliente.mapper.ClienteMapper;
import com.gestorbancario.clientes.crosscutting.persistence.cliente.repository.ClienteRepository;
import com.gestorbancario.clientes.domain.exception.NotFoundException;
import com.gestorbancario.clientes.domain.model.Cliente;
import com.gestorbancario.clientes.modules.clientes.dataproviders.IClienteDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ClienteDataProvider implements IClienteDataProvider {

    private final ClienteRepository repository;
    private final ClienteMapper mapper;

    @Override
    public Cliente save(Cliente cliente) {

        ClienteEntity entity;

        if (cliente.getId() == null) {
            entity = mapper.toEntity(cliente);
        } else {

            entity = repository.findById(cliente.getId())
                    .orElseThrow(() -> new NotFoundException("CLIENTE_NO_ENCONTRADO", "Cliente no encontrado"));

            mapper.updateEntity(cliente, entity);

        }

        return mapper.toDomain(repository.saveAndFlush(entity));

    }

    @Override
    public Optional<Cliente> findByClienteId(String clienteId) {

        return repository.findByClienteId(clienteId).map(mapper::toDomain);

    }

    @Override
    public Optional<Cliente> findByClienteIdForUpdate(String clienteId) {

        return repository.findByClienteIdForUpdate(clienteId).map(mapper::toDomain);

    }

    @Override
    public Optional<Cliente> findByIdentificacion(String identificacion) {

        return repository.findByIdentificacion(identificacion).map(mapper::toDomain);

    }

    @Override
    public List<Cliente> findAll(int page, int size) {

        return repository.findAll(PageRequest.of(page, size, Sort.by("id")))
                .stream()
                .map(mapper::toDomain)
                .toList();

    }

}
