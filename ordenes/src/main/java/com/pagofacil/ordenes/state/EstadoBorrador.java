package com.pagofacil.ordenes.state;

import com.pagofacil.ordenes.model.OrdenPago;
import com.pagofacil.ordenes.observer.Eventos;

public class EstadoBorrador implements EstadoOrden {

    @Override
    public String getNombre() { return "Borrador"; }

    @Override
    public void confirmar(OrdenPago orden) {
        if (orden.getCliente().isEmpty()) {
            orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "Ingrese el nombre del cliente para confirmar");
            return;
        }
        if (orden.getCarrito().estaVacio()) {
            orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "El carrito está vacío; agregue al menos un servicio");
            return;
        }
        orden.cambiarEstado(new EstadoConfirmada());
        orden.notificarObservadores(Eventos.ORDEN_CONFIRMADA,
                "Total a pagar: S/ " + String.format("%.2f", orden.getCarrito().total()));
    }

    @Override
    public void pagar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "No se puede pagar un borrador: primero confirme la orden");
    }

    @Override
    public void editar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "La orden ya es editable");
    }

    @Override
    public void anular(OrdenPago orden) {
        orden.cambiarEstado(new EstadoAnulada());
        orden.notificarObservadores(Eventos.ORDEN_ANULADA, "Orden anulada antes de confirmar");
    }

    @Override
    public boolean permiteEdicion() { return true; }

    @Override
    public boolean esFinal() { return false; }
}