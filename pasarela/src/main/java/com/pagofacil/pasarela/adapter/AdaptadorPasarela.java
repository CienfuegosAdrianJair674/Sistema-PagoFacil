package com.pagofacil.pasarela.adapter;

import com.pagofacil.pasarela.factorymethod.ProcesadorPago;
import java.util.Locale;

public class AdaptadorPasarela implements ProcesadorPago {

    private PasarelaExterna pasarela;

    public AdaptadorPasarela(PasarelaExterna pasarela) {
        this.pasarela = pasarela;
    }

    @Override
    public String procesar(double monto, String moneda) {
        boolean aprobado = pasarela.realizarTransaccion(monto, moneda);
        if (aprobado) {
            return "Pago aprobado por la pasarela externa por " + moneda + " " + String.format(Locale.US, "%.2f", monto);
        }
        return "Pago rechazado por la pasarela externa";
    }
}