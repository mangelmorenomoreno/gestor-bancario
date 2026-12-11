package com.gestorbancario.cuentas.modules.movimientos.usecase;

import com.gestorbancario.cuentas.domain.model.MovimientoDetalle;
import com.gestorbancario.cuentas.modules.movimientos.usecase.command.MovimientoCommand;

import java.util.List;

public interface IMovimientoService {

    MovimientoDetalle create(MovimientoCommand command);

    MovimientoDetalle update(Long id, MovimientoCommand command);

    MovimientoDetalle findById(Long id);

    List<MovimientoDetalle> findAll(String numeroCuenta, int page, int size);

}
