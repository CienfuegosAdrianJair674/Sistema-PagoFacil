package com.pagofacil.ordenes.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public class ItemEmbebido {

    private String nombre;
    private double monto;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
}