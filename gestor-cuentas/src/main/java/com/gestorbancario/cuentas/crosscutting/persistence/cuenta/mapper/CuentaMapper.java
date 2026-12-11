package com.gestorbancario.cuentas.crosscutting.persistence.cuenta.mapper;

import com.gestorbancario.cuentas.crosscutting.persistence.clientereferencia.entity.ClienteReferenciaEntity;
import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.entity.CuentaEntity;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.CuentaDetalle;
import com.gestorbancario.cuentas.domain.model.ClienteReferencia;
import org.springframework.stereotype.Component;

@Component
public class CuentaMapper {

    public Cuenta toDomain(CuentaEntity entity) {

        return new Cuenta(entity.getId(), entity.getCliente().getId(),
                entity.getNumeroCuenta(), entity.getTipoCuenta(), entity.getSaldoInicial(),
                entity.getSaldoDisponible(), entity.isEstado());

    }

    public CuentaDetalle toDetalle(CuentaEntity entity) {

        ClienteReferenciaEntity cliente = entity.getCliente();

        ClienteReferencia referencia = new ClienteReferencia(cliente.getId(), cliente.getClienteId(),
                cliente.getNombre(), cliente.isEstado(), cliente.getVersion());

        return new CuentaDetalle(toDomain(entity), referencia);

    }

    public CuentaEntity toEntity(Cuenta cuenta, ClienteReferenciaEntity cliente) {

        if (!cuenta.getClienteId().equals(cliente.getId())) {
            throw new IllegalArgumentException("El cliente no corresponde a la cuenta");
        }

        return new CuentaEntity(cliente, cuenta.getNumeroCuenta(), cuenta.getTipoCuenta(),
                cuenta.getSaldoInicial(), cuenta.getSaldoDisponible(), cuenta.isEstado());

    }

    public void updateEntity(Cuenta cuenta, CuentaEntity entity) {

        entity.actualizarTipo(cuenta.getTipoCuenta());
        entity.actualizarSaldo(cuenta.getSaldoDisponible());
        entity.actualizarEstado(cuenta.isEstado());

    }

}
