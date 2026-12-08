package com.pagofacil.ordenes.state;

import com.pagofacil.ordenes.model.OrdenPago;
import com.pagofacil.ordenes.model.ResultadoCobro;
import com.pagofacil.ordenes.observer.Eventos;

public class EstadoRechazada implements EstadoOrden {

    @Override
    public String getNombre() { return "Rechazada"; }

    @Override
    public void confirmar(OrdenPago orden) {
        orden.notificarObservadores(Eventos.OPERACION_INVALIDA, "La orden ya fue confirmada; use Pagar para reintentar");
    }

    @Override
    public void pagar(OrdenPago orden) {
        ResultadoCobro resultado = orden.intentarPago();
        if (resultado.isAprobado()) {
            orden.cambiarEstado(new EstadoPagada());
            orden.notificarObservadores(Eventos.PAGO_APROBADO, resultado.getMensaje());
        } else {
            orden.notificarObservadores(Eventos.PAGO_RECHAZADO, resultado.getMensaje());
        }
    }

    @Override
    public void editar(OrdenPago orden) {
        orden.cambiarEstado(new EstadoBorrador());
    }

    @Override
    public void anular(OrdenPago orden) {
        orden.cambiarEstado(new EstadoAnulada());
        orden.notificarObservadores(Eventos.ORDEN_ANULADA, "Orden anulada tras un pago rechazado");
    }

    @Override
    public boolean permiteEdicion() { return false; }

    @Override
    public boolean esFinal() { return false; }
}