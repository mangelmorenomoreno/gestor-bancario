package com.gestorbancario.cuentas.domain.model;

import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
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
    private final ClaseMovimiento claseMovimiento;
    private final Long movimientoOrigenId;
    private final String operacionId;

    public Movimiento(Long id, Long cuentaId, Instant fecha, TipoMovimiento tipoMovimiento,
                      BigDecimal valor, BigDecimal saldo) {

        this(id, cuentaId, fecha, tipoMovimiento, valor, saldo, ClaseMovimiento.NORMAL, null, null);

    }

    public Movimiento(Long id, Long cuentaId, Instant fecha, TipoMovimiento tipoMovimiento,
                      BigDecimal valor, BigDecimal saldo, ClaseMovimiento claseMovimiento,
                      Long movimientoOrigenId, String operacionId) {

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
        this.claseMovimiento = Objects.requireNonNull(claseMovimiento, "La clase de movimiento es obligatoria");

        if ((claseMovimiento == ClaseMovimiento.NORMAL && movimientoOrigenId != null)
                || (claseMovimiento != ClaseMovimiento.NORMAL
                && (movimientoOrigenId == null || movimientoOrigenId <= 0))) {

            throw new IllegalArgumentException("Origen de movimiento inválido");

        }

        if (operacionId != null && !operacionId.matches("[a-zA-Z0-9_-]{1,80}")) {
            throw new IllegalArgumentException("Identificador de operación inválido");
        }

        this.movimientoOrigenId = movimientoOrigenId;
        this.operacionId = operacionId;

    }

    public static Movimiento crear(Long cuentaId, Instant fecha, BigDecimal valor, BigDecimal saldo) {

        BigDecimal importe = Importe.validar(valor);
        TipoMovimiento tipo = importe.signum() > 0 ? TipoMovimiento.DEPOSITO : TipoMovimiento.RETIRO;

        return new Movimiento(null, cuentaId, fecha, tipo, importe, saldo);

    }

    public Movimiento conOperacion(ClaseMovimiento clase, Long origenId, String operacionId) {

        return new Movimiento(id, cuentaId, fecha, tipoMovimiento, valor, saldo,
                clase, origenId, operacionId);

    }

    public ClaseMovimiento getClaseMovimiento() {
        return claseMovimiento;
    }

    public Long getMovimientoOrigenId() {
        return movimientoOrigenId;
    }

    public String getOperacionId() {
        return operacionId;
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
