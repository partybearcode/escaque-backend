package com.escaque.backend.exception;

public class CampoNoValidoException extends RuntimeException {

    private final String campo;

    public CampoNoValidoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
