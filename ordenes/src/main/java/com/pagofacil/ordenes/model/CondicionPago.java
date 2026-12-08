package com.pagofacil.ordenes.model;

public enum CondicionPago {
    NINGUNA("Sin ajuste"),
    PUNTUAL("Pago puntual (descuento)"),
    MORA("Pago con mora (recargo)");

    private final String etiqueta;

    CondicionPago(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}