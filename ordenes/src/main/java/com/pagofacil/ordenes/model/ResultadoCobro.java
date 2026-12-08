package com.pagofacil.ordenes.model;

public class ResultadoCobro {

    private boolean aprobado;
    private String mensaje;

    public ResultadoCobro(boolean aprobado, String mensaje) {
        this.aprobado = aprobado;
        this.mensaje = mensaje;
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public String getMensaje() {
        return mensaje;
    }
}