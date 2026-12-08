package com.pagofacil.ordenes.observer;

/**
 * Patrón Observer - rol OBSERVER.
 * Cualquier objeto interesado en los cambios de un {@link Sujeto}
 * implementa esta interfaz. El sujeto no conoce las clases concretas
 * de sus observadores, solo esta abstracción (bajo acoplamiento).
 */

public interface Observador {

    /**
     * @param fuente  sujeto que originó la notificación (modelo "pull": el observador
     *                puede consultarle datos adicionales)
     * @param evento  tipo de evento, ver {@link Eventos}
     * @param detalle descripción legible del evento
     */
    void actualizar(Sujeto fuente, String evento, String detalle);
}