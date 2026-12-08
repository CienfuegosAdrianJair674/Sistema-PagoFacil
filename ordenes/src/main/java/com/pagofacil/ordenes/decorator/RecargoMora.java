package com.pagofacil.ordenes.decorator;

import com.pagofacil.ordenes.composite.ComponenteServicio;
import com.pagofacil.ordenes.singleton.ConfiguracionSistema;

public class RecargoMora extends DecoradorServicio {

    public RecargoMora(ComponenteServicio servicio) {
        super(servicio);
    }

    @Override
    public double calcularMonto() {
        double tasa = ConfiguracionSistema.getInstancia().getTasaMora();
        return servicio.calcularMonto() * (1 + tasa);
    }

    @Override
    public String getNombre() {
        return servicio.getNombre() + " + recargo por mora";
    }
}