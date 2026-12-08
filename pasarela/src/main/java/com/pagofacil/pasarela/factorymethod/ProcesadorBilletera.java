package com.pagofacil.pasarela.factorymethod;

import java.util.Locale;

public class ProcesadorBilletera implements ProcesadorPago {

    @Override
    public String procesar(double monto, String moneda) {
        return "Pago con billetera digital aprobado por " + moneda + " " + String.format(Locale.US, "%.2f", monto);
    }
}