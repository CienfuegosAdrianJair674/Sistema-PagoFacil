package com.pagofacil.ordenes.state;

import com.pagofacil.ordenes.model.OrdenPago;

public interface EstadoOrden {

    String getNombre();

    void confirmar(OrdenPago orden);

    void pagar(OrdenPago orden);

    void editar(OrdenPago orden);

    void anular(OrdenPago orden);

    boolean permiteEdicion();

    boolean esFinal();
}