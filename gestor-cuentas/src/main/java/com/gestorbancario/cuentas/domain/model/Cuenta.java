package com.gestorbancario.cuentas.domain.model;

import com.gestorbancario.cuentas.domain.enums.TipoCuenta;
import com.gestorbancario.cuentas.domain.exception.CuentaInactivaException;
import com.gestorbancario.cuentas.domain.exception.MovimientoInvalidoException;
import com.gestorbancario.cuentas.domain.exception.SaldoNoDisponibleException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class Cuenta {

    private final Long id;
    private final Long clienteId;
    private final String numeroCuenta;
    private TipoCuenta tipoCuenta;
    private final BigDecimal saldoInicial;

    private BigDecimal saldoDisponible;
    private boolean estado;

    public Cuenta(Long id, Long clienteId, String numeroCuenta, TipoCuenta tipoCuenta,
                  BigDecimal saldoInicial, BigDecimal saldoDisponible, boolean estado) {

        if (clienteId == null || clienteId <= 0) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }

        if (numeroCuenta == null || numeroCuenta.isBlank() || numeroCuenta.strip().length() > 30) {
            throw new IllegalArgumentException("Número de cuenta inválido");
        }

        this.id = id;
        this.clienteId = clienteId;
        this.numeroCuenta = numeroCuenta.strip();
        this.tipoCuenta = Objects.requireNonNull(tipoCuenta, "El tipo de cuenta es obligatorio");
        this.saldoInicial = Importe.saldo(saldoInicial);
        this.saldoDisponible = Importe.saldo(saldoDisponible);
        this.estado = estado;

    }

    public static Cuenta crear(Long clienteId, String numeroCuenta, TipoCuenta tipoCuenta,
                               BigDecimal saldoInicial, boolean estado) {

        return new Cuenta(null, clienteId, numeroCuenta, tipoCuenta, saldoInicial, saldoInicial, estado);

    }

    public Movimiento registrarMovimiento(BigDecimal valor, Instant fecha) {

        if (!estado) {
            throw new CuentaInactivaException();
        }

        BigDecimal importe = Importe.validar(valor);

        if (importe.signum() == 0) {
            throw new MovimientoInvalidoException();
        }

        BigDecimal nuevoSaldo = saldoDisponible.add(importe);

        if (nuevoSaldo.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }

        Movimiento movimiento = Movimiento.crear(id, fecha, importe, nuevoSaldo);
        this.saldoDisponible = movimiento.getSaldo();

        return movimiento;

    }

    public void actualizarTipo(TipoCuenta tipoCuenta) {
        this.tipoCuenta = Objects.requireNonNull(tipoCuenta, "El tipo de cuenta es obligatorio");
    }

    public void activar() {
        this.estado = true;
    }

    public void inactivar() {
        this.estado = false;
    }

    public Long getId() {
        return id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public TipoCuenta getTipoCuenta() {
        return tipoCuenta;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public BigDecimal getSaldoDisponible() {
        return saldoDisponible;
    }

    public boolean isEstado() {
        return estado;
    }

}
