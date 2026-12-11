package com.gestorbancario.cuentas.modules.movimientos.usecase;

import com.gestorbancario.cuentas.domain.enums.ClaseMovimiento;
import com.gestorbancario.cuentas.domain.enums.TipoMovimiento;
import com.gestorbancario.cuentas.domain.exception.ConflictException;
import com.gestorbancario.cuentas.domain.exception.MovimientoInvalidoException;
import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.model.Cuenta;
import com.gestorbancario.cuentas.domain.model.Movimiento;
import com.gestorbancario.cuentas.domain.model.MovimientoDetalle;
import com.gestorbancario.cuentas.modules.cuentas.dataproviders.ICuentaDataProvider;
import com.gestorbancario.cuentas.modules.movimientos.dataproviders.IMovimientoDataProvider;
import com.gestorbancario.cuentas.modules.movimientos.usecase.command.MovimientoCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovimientoService implements IMovimientoService {

    private final ICuentaDataProvider cuentaDataProvider;
    private final IMovimientoDataProvider movimientoDataProvider;

    @Override
    @Transactional
    public MovimientoDetalle create(MovimientoCommand command) {

        validarValor(command);

        if (command.numeroCuenta() == null || !command.numeroCuenta().matches("[0-9]{1,30}")) {
            throw new IllegalArgumentException("Número de cuenta inválido");
        }

        Cuenta cuenta = cuentaDataProvider.findByNumeroCuentaForUpdate(command.numeroCuenta())
                .orElseThrow(this::cuentaNoEncontrada).cuenta();

        String operacionId = operacionId(command);

        var anterior = movimientoDataProvider.findByOperacion(cuenta.getId(), operacionId);

        if (anterior.isPresent()) {
            return repetir(anterior.get(), cuenta, command, ClaseMovimiento.NORMAL, null);
        }

        Instant fecha = fechaMovimiento(cuenta.getId(), command.fecha());
        Movimiento movimiento = cuenta.registrarMovimiento(command.valor(), fecha)
                .conOperacion(ClaseMovimiento.NORMAL, null, operacionId);

        cuentaDataProvider.save(cuenta);

        return movimientoDataProvider.save(movimiento);

    }

    @Override
    @Transactional
    public MovimientoDetalle update(Long id, MovimientoCommand command) {

        validarValor(command);

        Movimiento original = movimientoDataProvider.findById(id)
                .orElseThrow(this::movimientoNoEncontrado);

        Cuenta cuenta = cuentaDataProvider.findByIdForUpdate(original.getCuentaId())
                .orElseThrow(this::cuentaNoEncontrada).cuenta();

        if (command.numeroCuenta() != null && !cuenta.getNumeroCuenta().equals(command.numeroCuenta())) {
            throw new IllegalArgumentException("No se puede cambiar la cuenta del movimiento");
        }

        String operacionId = operacionId(command);
        var anterior = movimientoDataProvider.findByOperacion(cuenta.getId(), operacionId);

        if (anterior.isPresent()) {
            return repetir(anterior.get(), cuenta, command, ClaseMovimiento.CORRECCION, id);
        }

        if (original.getClaseMovimiento() == ClaseMovimiento.REVERSO
                || movimientoDataProvider.existeReverso(id)) {

            throw new ConflictException("MOVIMIENTO_YA_CORREGIDO", "El movimiento no admite una nueva corrección");

        }

        Instant fecha = fechaMovimiento(cuenta.getId(), command.fecha());

        Movimiento reverso = cuenta.registrarMovimiento(original.getValor().negate(), fecha)
                .conOperacion(ClaseMovimiento.REVERSO, id, null);

        Movimiento correccion = cuenta.registrarMovimiento(command.valor(), fecha)
                .conOperacion(ClaseMovimiento.CORRECCION, id, operacionId);

        cuentaDataProvider.save(cuenta);
        movimientoDataProvider.save(reverso);

        return movimientoDataProvider.save(correccion);

    }

    @Override
    public MovimientoDetalle findById(Long id) {

        return movimientoDataProvider.findDetalleById(id)
                .orElseThrow(this::movimientoNoEncontrado);

    }

    @Override
    public List<MovimientoDetalle> findAll(String numeroCuenta, int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Paginación inválida");
        }

        return movimientoDataProvider.findAll(numeroCuenta, page, size);

    }

    private void validarValor(MovimientoCommand command) {

        if (command.valor() == null) {
            throw new IllegalArgumentException("El valor es obligatorio");
        }

        if (command.valor().signum() == 0) {
            throw new MovimientoInvalidoException();
        }

        TipoMovimiento tipo = command.valor().signum() > 0 ? TipoMovimiento.DEPOSITO : TipoMovimiento.RETIRO;

        if (command.tipoMovimiento() != null && command.tipoMovimiento() != tipo) {
            throw new IllegalArgumentException("El tipo de movimiento no corresponde al valor");
        }

        if (command.valor().stripTrailingZeros().scale() > 2
                || command.valor().precision() - command.valor().scale() > 17) {
            throw new IllegalArgumentException("Importe inválido");
        }

    }

    private String operacionId(MovimientoCommand command) {

        String clave = command.operacionId() == null ? UUID.randomUUID().toString() : command.operacionId();

        if (!clave.matches("[a-zA-Z0-9_-]{1,80}")) {
            throw new IllegalArgumentException("Identificador de operación inválido");
        }

        return clave;

    }

    private Instant fechaMovimiento(Long cuentaId, Instant solicitada) {

        Instant ahora = Instant.now().truncatedTo(ChronoUnit.MICROS);
        Instant fecha = solicitada == null ? ahora : solicitada.truncatedTo(ChronoUnit.MICROS);

        if (fecha.isAfter(ahora)) {
            throw new IllegalArgumentException("La fecha del movimiento no puede ser futura");
        }

        if (movimientoDataProvider.findUltimaFecha(cuentaId).filter(fecha::isBefore).isPresent()) {
            throw new ConflictException("FECHA_MOVIMIENTO_INVALIDA", "La fecha es anterior al último movimiento");
        }

        return fecha;

    }

    private MovimientoDetalle repetir(Movimiento anterior, Cuenta cuenta, MovimientoCommand command,
                                      ClaseMovimiento clase, Long origenId) {

        if (anterior.getClaseMovimiento() != clase
                || !Objects.equals(anterior.getMovimientoOrigenId(), origenId)
                || anterior.getValor().compareTo(command.valor()) != 0
                || (command.fecha() != null
                && !anterior.getFecha().equals(command.fecha().truncatedTo(ChronoUnit.MICROS)))) {

            throw new ConflictException("OPERACION_DUPLICADA", "La clave de operación ya fue utilizada con otros datos");

        }

        return new MovimientoDetalle(anterior, cuenta.getNumeroCuenta());

    }

    private NotFoundException cuentaNoEncontrada() {
        return new NotFoundException("CUENTA_NO_ENCONTRADA", "Cuenta no encontrada");
    }

    private NotFoundException movimientoNoEncontrado() {
        return new NotFoundException("MOVIMIENTO_NO_ENCONTRADO", "Movimiento no encontrado");
    }

}
