package com.pagofacil.ordenes.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordenes")
public class OrdenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String cliente;

    private String estado;

    private String medioPago;

    private String condicion;

    @Embedded
    private ReciboEmbebido recibo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "orden_servicios", joinColumns = @JoinColumn(name = "orden_id"))
    @OrderColumn(name = "posicion")
    private List<ItemEmbebido> servicios = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "orden_actividad", joinColumns = @JoinColumn(name = "orden_id"))
    @OrderColumn(name = "posicion")
    @Column(name = "linea", length = 500)
    private List<String> actividad = new ArrayList<>();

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
    public ReciboEmbebido getRecibo() { return recibo; }
    public void setRecibo(ReciboEmbebido recibo) { this.recibo = recibo; }
    public List<ItemEmbebido> getServicios() { return servicios; }
    public void setServicios(List<ItemEmbebido> servicios) { this.servicios = servicios; }
    public List<String> getActividad() { return actividad; }
    public void setActividad(List<String> actividad) { this.actividad = actividad; }
}