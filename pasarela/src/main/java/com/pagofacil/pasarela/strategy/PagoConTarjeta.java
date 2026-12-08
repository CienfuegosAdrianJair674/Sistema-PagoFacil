package com.pagofacil.pasarela.strategy;

import com.pagofacil.pasarela.factorymethod.FabricaTarjeta;

public class PagoConTarjeta implements EstrategiaPago {

    @Override
    public String getNombre() {
        return "TARJETA";
    }

    @Override
    public ResultadoPago pagar(double monto, String moneda) {
        return new ResultadoPago(true, new FabricaTarjeta().pagar(monto, moneda));
    }
}