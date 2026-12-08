package com.pagofacil.ordenes.observer;

public interface Sujeto {

    void agregarObservador(Observador observador);

    void quitarObservador(Observador observador);

    void notificarObservadores(String evento, String detalle);
}