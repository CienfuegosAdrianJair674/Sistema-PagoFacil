package com.pagofacil.ordenes.state;

import com.pagofacil.ordenes.model.OrdenPago;
import com.pagofacil.ordenes.observer.Eventos;

public class EstadoPagada implements EstadoOrden {

    @Override
    public String getNombre() { return "Pagada"; }

    @Override
    public void confirmar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "La orden ya fue pagada");
    }

    @Override
    public void pagar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "La orden ya fue pagada; no se cobra dos veces");
    }

    @Override
    public void editar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "No se puede editar una orden pagada");
    }

    @Override
    public void anular(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "No se puede anular una orden ya pagada");
    }

    @Override
    public boolean permiteEdicion() { return false; }

    @Override
    public boolean esFinal() { return true; }
}