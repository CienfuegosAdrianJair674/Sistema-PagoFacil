package com.pagofacil.pasarela.factorymethod;

public abstract class FabricaProcesador {

    public abstract ProcesadorPago crearProcesador();

    public String pagar(double monto, String moneda) {
        ProcesadorPago procesador = crearProcesador();
        return procesador.procesar(monto, moneda);
    }
}