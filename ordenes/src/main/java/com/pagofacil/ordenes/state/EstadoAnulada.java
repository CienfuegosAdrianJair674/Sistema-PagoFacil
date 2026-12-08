package com.pagofacil.ordenes.state;

import com.pagofacil.ordenes.model.OrdenPago;
import com.pagofacil.ordenes.observer.Eventos;

public class EstadoAnulada implements EstadoOrden {

    @Override
    public String getNombre() { return "Anulada"; }

    @Override
    public void confirmar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "La orden está anulada");
    }

    @Override
    public void pagar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "No se puede pagar una orden anulada");
    }

    @Override
    public void editar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "No se puede editar una orden anulada");
    }

    @Override
    public void anular(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "La orden ya está anulada");
    }

    @Override
    public boolean permiteEdicion() { return false; }

    @Override
    public boolean esFinal() { return true; }
}