package com.pagofacil.ordenes.dto;

import java.util.List;

public class OrdenResponse {

    private int id;
    private String cliente;
    private String estado;
    private String medioPago;
    private String condicion;
    private List<String> servicios;
    private double montoBase;
    private double total;
    private String recibo;
    private List<Double> montos;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getMedioPago() { return medioPago; }
    public void setMedioPago(String medioPago) { this.medioPago = medioPago; }
    public String getCondicion() { return condicion; }
    public void setCondicion(String condicion) { this.condicion = condicion; }
    public List<String> getServicios() { return servicios; }
    public void setServicios(List<String> servicios) { this.servicios = servicios; }
    public double getMontoBase() { return montoBase; }
    public void setMontoBase(double montoBase) { this.montoBase = montoBase; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getRecibo() { return recibo; }
    public void setRecibo(String recibo) { this.recibo = recibo; }
    public List<Double> getMontos() { return montos; }
    public void setMontos(List<Double> montos) { this.montos = montos; }
}