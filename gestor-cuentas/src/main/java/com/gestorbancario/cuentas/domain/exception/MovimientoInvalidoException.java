package com.gestorbancario.cuentas.domain.exception;

public class MovimientoInvalidoException extends DomainException {

    public MovimientoInvalidoException() {
        super("MOVIMIENTO_INVALIDO", "El valor del movimiento no puede ser cero");
    }

}
