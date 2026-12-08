package com.pagofacil.pasarela.strategy;

import com.pagofacil.pasarela.adapter.AdaptadorPasarela;
import com.pagofacil.pasarela.adapter.PasarelaExterna;
import com.pagofacil.pasarela.factorymethod.ProcesadorPago;

public class PagoConPasarela implements EstrategiaPago {

    @Override
    public String getNombre() {
        return "PASARELA";
    }

    @Override
    public ResultadoPago pagar(double monto, String moneda) {
        ProcesadorPago procesador = new AdaptadorPasarela(new PasarelaExterna());
        String mensaje = procesador.procesar(monto, moneda);

        // si el mensaje empieza con "Pago rechazado" no se aprobo
        boolean aprobado = !mensaje.startsWith("Pago rechazado");
        return new ResultadoPago(aprobado, mensaje);
    }
}