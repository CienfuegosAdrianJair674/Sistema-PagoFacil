package com.pagofacil.pasarela.strategy;

public class ResultadoPago {

    private boolean aprobado;
    private String mensaje;

    public ResultadoPago(boolean aprobado, String mensaje) {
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