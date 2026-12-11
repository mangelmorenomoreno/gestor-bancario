package com.gestorbancario.cuentas.domain.model;

import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.exception.MovimientoInvalidoException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class Movimiento {

    private final Long id;
    private final Long cuentaId;
    private final Instant fecha;
    private final TipoMovimiento tipoMovimiento;
    private final BigDecimal valor;
    private final BigDecimal saldo;

    public Movimiento(Long id, Long cuentaId, Instant fecha, TipoMovimiento tipoMovimiento,
                      BigDecimal valor, BigDecimal saldo) {

        if (cuentaId == null || cuentaId <= 0) {
            throw new IllegalArgumentException("La cuenta debe estar registrada");
        }

        this.id = id;
        this.cuentaId = cuentaId;
        this.fecha = Objects.requireNonNull(fecha, "La fecha es obligatoria");
        this.valor = Importe.validar(valor);
        this.saldo = Importe.saldo(saldo);

        if (this.valor.signum() == 0) {
            throw new MovimientoInvalidoException();
        }

        TipoMovimiento tipo = this.valor.signum() > 0 ? TipoMovimiento.DEPOSITO : TipoMovimiento.RETIRO;

        if (tipoMovimiento != tipo) {
            throw new IllegalArgumentException("El tipo de movimiento no corresponde al valor");
        }

        this.tipoMovimiento = tipoMovimiento;

    }

    public static Movimiento crear(Long cuentaId, Instant fecha, BigDecimal valor, BigDecimal saldo) {

        BigDecimal importe = Importe.validar(valor);
        TipoMovimiento tipo = importe.signum() > 0 ? TipoMovimiento.DEPOSITO : TipoMovimiento.RETIRO;

        return new Movimiento(null, cuentaId, fecha, tipo, importe, saldo);

    }

    public Long getId() {
        return id;
    }

    public Long getCuentaId() {
        return cuentaId;
    }

    public Instant getFecha() {
        return fecha;
    }

    public TipoMovimiento getTipoMovimiento() {
        return tipoMovimiento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

}
