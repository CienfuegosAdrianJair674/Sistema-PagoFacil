package com.pagofacil.catalogo.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "servicios")
public class ServicioEntity {

    @Id
    private int id;

    private String nombre;
    private double monto;

    private String tipo;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "paquete_servicios",
            joinColumns = @JoinColumn(name = "paquete_id"),
            inverseJoinColumns = @JoinColumn(name = "servicio_id"))
    @OrderColumn(name = "posicion")
    private List<ServicioEntity> incluye = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public List<ServicioEntity> getIncluye() { return incluye; }
    public void setIncluye(List<ServicioEntity> incluye) { this.incluye = incluye; }
}