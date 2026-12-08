package com.pagofacil.ordenes.observer;

public class DetectorOperacionInvalida implements Observador {

    private String ultimoMensaje;

    @Override
    public void actualizar(Sujeto fuente, String evento, String detalle) {
        if (Eventos.OPERACION_INVALIDA.equals(evento)) {
            ultimoMensaje = detalle;
        }
    }

    public void limpiar() {
        ultimoMensaje = null;
    }

    public boolean hayError() {
        return ultimoMensaje != null;
    }

    public String getMensaje() {
        return ultimoMensaje;
    }
}