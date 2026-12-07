package com.pagofacil.catalogo.dto;

import java.util.List;

public class ServicioResponse {

    private int id;
    private String nombre;
    private double monto;
    private String tipo;
    private List<String> incluye;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public List<String> getIncluye() {
        return incluye;
    }

    public void setIncluye(List<String> incluye) {
        this.incluye = incluye;
    }
}