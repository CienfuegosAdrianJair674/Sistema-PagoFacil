package com.pagofacil.ordenes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ReciboEmbebido {

    private String reciboNumero;
    private String reciboCliente;

    @Column(length = 500)
    private String reciboServicios;

    private Double reciboMontoBase;
    private Double reciboTotal;
    private String reciboMedioPago;
    private String reciboMoneda;

    public String getReciboNumero() { return reciboNumero; }
    public void setReciboNumero(String reciboNumero) { this.reciboNumero = reciboNumero; }
    public String getReciboCliente() { return reciboCliente; }
    public void setReciboCliente(String reciboCliente) { this.reciboCliente = reciboCliente; }
    public String getReciboServicios() { return reciboServicios; }
    public void setReciboServicios(String reciboServicios) { this.reciboServicios = reciboServicios; }
    public Double getReciboMontoBase() { return reciboMontoBase; }
    public void setReciboMontoBase(Double reciboMontoBase) { this.reciboMontoBase = reciboMontoBase; }
    public Double getReciboTotal() { return reciboTotal; }
    public void setReciboTotal(Double reciboTotal) { this.reciboTotal = reciboTotal; }
    public String getReciboMedioPago() { return reciboMedioPago; }
    public void setReciboMedioPago(String reciboMedioPago) { this.reciboMedioPago = reciboMedioPago; }
    public String getReciboMoneda() { return reciboMoneda; }
    public void setReciboMoneda(String reciboMoneda) { this.reciboMoneda = reciboMoneda; }
}