package com.escaque.backend.exception;

public class DatoNoValidoException extends RuntimeException {

    public DatoNoValidoException(String mensaje) {
        super(mensaje);
    }
}
