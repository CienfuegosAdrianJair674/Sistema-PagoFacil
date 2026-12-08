package com.pagofacil.ordenes.client;

public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String servicio) {
        super("El servicio " + servicio + " no está disponible en este momento");
    }
}