package com.pagofacil.ordenes.model;

import com.pagofacil.ordenes.composite.ComponenteServicio;
import com.pagofacil.ordenes.composite.PaqueteServicios;
import com.pagofacil.ordenes.decorator.DescuentoPuntualidad;
import com.pagofacil.ordenes.decorator.RecargoMora;
import com.pagofacil.ordenes.observer.Eventos;
import com.pagofacil.ordenes.observer.SujetoBase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Carrito extends SujetoBase {

    private final List<ComponenteServicio> items = new ArrayList<>();
    private CondicionPago condicion = CondicionPago.NINGUNA;

    public void agregar(ComponenteServicio servicio) {
        items.add(servicio);
        notificarObservadores(Eventos.SERVICIO_AGREGADO, "Servicio agregado: " + servicio.getNombre());
    }

    public ComponenteServicio quitar(int indice) {
        ComponenteServicio quitado = items.remove(indice);
        notificarObservadores(Eventos.SERVICIO_QUITADO, "Servicio quitado: " + quitado.getNombre());
        return quitado;
    }

    public void vaciar() {
        int cantidad = items.size();
        items.clear();
        notificarObservadores(Eventos.CARRITO_VACIADO, "Carrito vaciado (" + cantidad + " servicios)");
    }

    public void setCondicion(CondicionPago nueva) {
        this.condicion = nueva;
        notificarObservadores(Eventos.CONDICION_CAMBIADA, "Condición: " + nueva.getEtiqueta());
    }

    public List<ComponenteServicio> getItems() {
        return Collections.unmodifiableList(items);
    }

    public CondicionPago getCondicion() {
        return condicion;
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public double montoBase() {
        double total = 0;
        for (ComponenteServicio s : items) {
            total += s.calcularMonto();
        }
        return total;
    }

    public ComponenteServicio construirServicio() {
        ComponenteServicio servicio;
        if (items.size() == 1) {
            servicio = items.get(0);
        } else {
            List<String> nombres = new ArrayList<>();
            for (ComponenteServicio s : items) {
                nombres.add(s.getNombre());
            }
            PaqueteServicios pedido = new PaqueteServicios("Pedido: " + String.join(" + ", nombres));
            for (ComponenteServicio s : items) {
                pedido.agregar(s);
            }
            servicio = pedido;
        }
        switch (condicion) {
            case PUNTUAL:
                return new DescuentoPuntualidad(servicio);
            case MORA:
                return new RecargoMora(servicio);
            default:
                return servicio;
        }
    }

    public double total() {
        return items.isEmpty() ? 0 : construirServicio().calcularMonto();
    }
}