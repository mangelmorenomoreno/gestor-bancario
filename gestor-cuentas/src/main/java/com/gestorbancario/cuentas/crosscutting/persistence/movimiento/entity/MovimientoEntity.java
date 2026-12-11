package com.gestorbancario.cuentas.crosscutting.persistence.movimiento.entity;

import com.gestorbancario.cuentas.crosscutting.persistence.cuenta.entity.CuentaEntity;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "movimiento")
public class MovimientoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private CuentaEntity cuenta;

    @Column(nullable = false)
    private Instant fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento", nullable = false, length = 20)
    private TipoMovimiento tipoMovimiento;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo;

    @Enumerated(EnumType.STRING)
    @Column(name = "clase_movimiento", nullable = false, length = 20)
    private ClaseMovimiento claseMovimiento;

    @Column(name = "movimiento_origen_id")
    private Long movimientoOrigenId;

    @Column(name = "operacion_id", length = 80)
    private String operacionId;

    public MovimientoEntity(CuentaEntity cuenta, Instant fecha, TipoMovimiento tipoMovimiento,
                             BigDecimal valor, BigDecimal saldo) {

        this(cuenta, fecha, tipoMovimiento, valor, saldo, ClaseMovimiento.NORMAL, null, null);

    }

    public MovimientoEntity(CuentaEntity cuenta, Instant fecha, TipoMovimiento tipoMovimiento,
                            BigDecimal valor, BigDecimal saldo, ClaseMovimiento claseMovimiento,
                            Long movimientoOrigenId, String operacionId) {

        this.cuenta = cuenta;
        this.fecha = fecha;
        this.tipoMovimiento = tipoMovimiento;
        this.valor = valor;
        this.saldo = saldo;
        this.claseMovimiento = claseMovimiento;
        this.movimientoOrigenId = movimientoOrigenId;
        this.operacionId = operacionId;

    }

}
