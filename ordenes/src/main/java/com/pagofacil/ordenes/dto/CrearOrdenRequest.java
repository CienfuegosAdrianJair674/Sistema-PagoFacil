package com.pagofacil.ordenes.dto;

public class CrearOrdenRequest {

    private String cliente;
    private String medioPago;

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public String getMedioPago() { return medioPago; }
    public void setMedioPago(String medioPago) { this.medioPago = medioPago; }
}