package com.pagofacil.pasarela.strategy;

public class ContextoPago {

    private EstrategiaPago estrategia;

    public ContextoPago(EstrategiaPago estrategia) {
        this.estrategia = estrategia;
    }

    public void setEstrategia(EstrategiaPago nueva) {
        this.estrategia = nueva;
    }

    public ResultadoPago ejecutar(double monto, String moneda) {
        return estrategia.pagar(monto, moneda);
    }
}