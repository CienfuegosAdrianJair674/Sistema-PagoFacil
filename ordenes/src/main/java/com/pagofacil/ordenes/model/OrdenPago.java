package com.pagofacil.ordenes.model;

import com.pagofacil.ordenes.builder.Recibo;
import com.pagofacil.ordenes.builder.ReciboDirector;
import com.pagofacil.ordenes.builder.ReciboServicioBuilder;
import com.pagofacil.ordenes.observer.Eventos;
import com.pagofacil.ordenes.observer.SujetoBase;
import com.pagofacil.ordenes.state.EstadoBorrador;
import com.pagofacil.ordenes.state.EstadoOrden;

public class OrdenPago extends SujetoBase {

    private int id;
    private final Carrito carrito;
    private final ProcesadorCobro cobrador;
    private EstadoOrden estado = new EstadoBorrador();
    private String cliente = "";
    private String medioPago = "TARJETA";
    private Recibo recibo;

    public OrdenPago(Carrito carrito, ProcesadorCobro cobrador) {
        this.carrito = carrito;
        this.cobrador = cobrador;
    }

    public void confirmar() { estado.confirmar(this); }
    public void pagar()     { estado.pagar(this); }
    public void editar()    { estado.editar(this); }
    public void anular()    { estado.anular(this); }

    public void cambiarEstado(EstadoOrden nuevo) {
        String anterior = estado.getNombre();
        this.estado = nuevo;
        notificarObservadores(Eventos.ESTADO_CAMBIADO, anterior + " -> " + nuevo.getNombre());
    }

    public ResultadoCobro intentarPago() {
        ReciboDirector director = new ReciboDirector(new ReciboServicioBuilder());
        this.recibo = director.construirRecibo(cliente, carrito.construirServicio(),
                carrito.montoBase(), medioPago);
        return cobrador.cobrar(recibo.getTotal(), recibo.getMoneda(), medioPago);
    }

    public int getId()                       { return id; }
    public void setId(int id)                { this.id = id; }
    public EstadoOrden getEstado()           { return estado; }
    public Carrito getCarrito()              { return carrito; }
    public String getCliente()               { return cliente; }
    public void setCliente(String cliente)   { this.cliente = cliente == null ? "" : cliente.trim(); }
    public String getMedioPago()             { return medioPago; }
    public Recibo getRecibo()                { return recibo; }

    public void setRecibo(Recibo recibo)     { this.recibo = recibo; }

    public void setMedioPago(String medioPago) {
        this.medioPago = medioPago;
        notificarObservadores(Eventos.MEDIO_CAMBIADO, "Medio de pago: " + medioPago);
    }
}