package com.pagofacil.pasarela.factorymethod;

import java.util.Locale;

public class ProcesadorTarjeta implements ProcesadorPago {

    @Override
    public String procesar(double monto, String moneda) {
        return "Pago con tarjeta aprobado por " + moneda + " " + String.format(Locale.US, "%.2f", monto);
    }
}