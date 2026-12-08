package com.pagofacil.ordenes.model;

public interface ProcesadorCobro {

    ResultadoCobro cobrar(double monto, String moneda, String medioPago);
}