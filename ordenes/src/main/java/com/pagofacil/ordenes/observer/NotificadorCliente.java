package com.pagofacil.ordenes.observer;

import com.pagofacil.ordenes.model.OrdenPago;

import java.util.function.Consumer;

public class NotificadorCliente implements Observador {

    private final Consumer<String> salida;

    public NotificadorCliente(Consumer<String> salida) {
        this.salida = salida;
    }

    @Override
    public void actualizar(Sujeto fuente, String evento, String detalle) {
        if (!(fuente instanceof OrdenPago)) {
            return;
        }
        OrdenPago orden = (OrdenPago) fuente;
        String cliente = orden.getCliente();
        switch (evento) {
            case Eventos.ORDEN_CONFIRMADA:
                salida.accept("[SMS a " + cliente + "] Su orden fue confirmada. " + detalle + ".");
                break;
            case Eventos.PAGO_APROBADO:
                salida.accept("[SMS a " + cliente + "] Pago aprobado. Recibo " + orden.getRecibo().getNumero()
                        + " por " + orden.getRecibo().getMoneda() + " "
                        + String.format("%.2f", orden.getRecibo().getTotal()) + ".");
                break;
            case Eventos.PAGO_RECHAZADO:
                salida.accept("[SMS a " + cliente + "] Su pago fue rechazado. Puede intentar con otro medio de pago.");
                break;
            case Eventos.ORDEN_ANULADA:
                salida.accept("[SMS a " + cliente + "] Su orden fue anulada.");
                break;
            default:
                break;
        }
    }
}