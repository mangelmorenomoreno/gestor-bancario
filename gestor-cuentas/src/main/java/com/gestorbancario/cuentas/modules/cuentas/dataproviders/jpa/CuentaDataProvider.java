package com.gestorbancario.cuentas.modules.cuentas.dataproviders.jpa;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.repository.ClienteReferenciaRepository;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.entity.CuentaEntity;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.mapper.CuentaMapper;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.repository.CuentaRepository;
import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.CuentaDetalle;
import com.gestorbancario.cuentas.modules.cuentas.dataproviders.ICuentaDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CuentaDataProvider implements ICuentaDataProvider {

    private final CuentaRepository repository;
    private final ClienteReferenciaRepository clienteRepository;
    private final CuentaMapper mapper;

    @Override
    public CuentaDetalle save(Cuenta cuenta) {

        CuentaEntity entity;

        if (cuenta.getId() == null) {

            var cliente = clienteRepository.getReferenceById(cuenta.getClienteId());
            entity = mapper.toEntity(cuenta, cliente);

        } else {

            entity = repository.findById(cuenta.getId())
                    .orElseThrow(() -> new NotFoundException("CUENTA_NO_ENCONTRADA", "Cuenta no encontrada"));

            mapper.updateEntity(cuenta, entity);

        }

        return mapper.toDetalle(repository.saveAndFlush(entity));

    }

    @Override
    public Optional<CuentaDetalle> findByNumeroCuenta(String numeroCuenta) {

        return repository.findByNumeroCuenta(numeroCuenta).map(mapper::toDetalle);

    }

    @Override
    public Optional<CuentaDetalle> findByNumeroCuentaForUpdate(String numeroCuenta) {

        return repository.findByNumeroCuentaForUpdate(numeroCuenta).map(mapper::toDetalle);

    }

    @Override
    public Optional<CuentaDetalle> findByIdForUpdate(Long id) {

        return repository.findByIdForUpdate(id).map(mapper::toDetalle);

    }

    @Override
    public boolean existsByNumeroCuenta(String numeroCuenta) {

        return repository.existsByNumeroCuenta(numeroCuenta);

    }

    @Override
    public List<CuentaDetalle> findAll(String clienteId, int page, int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));

        var cuentas = clienteId == null
                ? repository.findAll(pageable)
                : repository.findByCliente_ClienteId(clienteId, pageable);

        return cuentas.stream().map(mapper::toDetalle).toList();

    }

}
