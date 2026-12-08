package com.pagofacil.pasarela.strategy;

import com.pagofacil.pasarela.factorymethod.FabricaBilletera;

public class PagoConBilletera implements EstrategiaPago {

    @Override
    public String getNombre() {
        return "BILLETERA";
    }

    @Override
    public ResultadoPago pagar(double monto, String moneda) {
        return new ResultadoPago(true, new FabricaBilletera().pagar(monto, moneda));
    }
}