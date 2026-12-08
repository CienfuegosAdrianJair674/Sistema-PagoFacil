package com.pagofacil.pasarela.factorymethod;

public interface ProcesadorPago {
    String procesar(double monto, String moneda);
}