package com.pagofacil.pasarela.strategy;

public interface EstrategiaPago {

    String getNombre();

    ResultadoPago pagar(double monto, String moneda);
}