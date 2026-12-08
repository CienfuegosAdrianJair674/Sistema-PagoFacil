package com.pagofacil.pasarela.adapter;

// simula el sistema externo, rechaza los importes mayores a 10 000
public class PasarelaExterna {

    public boolean realizarTransaccion(double importe, String divisa) {
        return importe <= 10000;
    }
}