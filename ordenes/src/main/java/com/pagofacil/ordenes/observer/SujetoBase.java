package com.pagofacil.ordenes.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación reutilizable de {@link Sujeto}: administra la lista de
 * observadores. Los sujetos concretos (Carrito, OrdenPago)
 * la extienden para no repetir código.
 */

public abstract class SujetoBase implements Sujeto {

    private final List<Observador> observadores = new ArrayList<>();

    @Override
    public void agregarObservador(Observador observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    @Override
    public void quitarObservador(Observador observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificarObservadores(String evento, String detalle) {
        for (Observador o : new ArrayList<>(observadores)) {
            o.actualizar(this, evento, detalle);
        }
    }
}