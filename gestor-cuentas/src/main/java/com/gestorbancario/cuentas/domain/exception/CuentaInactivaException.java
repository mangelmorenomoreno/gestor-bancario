package com.gestorbancario.cuentas.domain.exception;

public class CuentaInactivaException extends DomainException {

    public CuentaInactivaException() {
        super("CUENTA_INACTIVA", "La cuenta está inactiva");
    }

}
