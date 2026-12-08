package com.pagofacil.pasarela.service;

import com.pagofacil.pasarela.dto.CobroRequest;
import com.pagofacil.pasarela.dto.CobroResponse;
import com.pagofacil.pasarela.model.Transaccion;
import com.pagofacil.pasarela.repository.TransaccionRepository;
import com.pagofacil.pasarela.strategy.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class PasarelaService {

    @Autowired
    TransaccionRepository repositorio;

    public CobroResponse procesar(CobroRequest request) {
        // el monto tiene que ser mayor a 0
        if (request.getMonto() <= 0) {
            return null;
        }

        // elijo la estrategia segun el medio de pago
        EstrategiaPago estrategia = elegirEstrategia(request.getMedioPago());
        if (estrategia == null) {
            return null;
        }

        // si no mandan moneda uso soles
        String moneda = request.getMoneda();
        if (moneda == null || moneda.isEmpty()) {
            moneda = "S/";
        }

        ContextoPago contexto = new ContextoPago(estrategia);
        ResultadoPago resultado = contexto.ejecutar(request.getMonto(), moneda);

        // guardo el cobro en el historial
        Transaccion transaccion = new Transaccion();
        transaccion.setMedioPago(estrategia.getNombre());
        transaccion.setMonto(request.getMonto());
        transaccion.setMoneda(moneda);
        transaccion.setAprobado(resultado.isAprobado());
        transaccion.setMensaje(resultado.getMensaje());
        repositorio.guardar(transaccion);

        return convertir(transaccion);
    }

    public List<CobroResponse> verHistorial() {
        List<CobroResponse> respuestas = new ArrayList<>();
        for (Transaccion t : repositorio.buscarTodas()) {
            respuestas.add(convertir(t));
        }
        return respuestas;
    }

    private EstrategiaPago elegirEstrategia(String medio) {
        if (medio == null) {
            return null;
        }
        if (medio.equalsIgnoreCase("TARJETA")) {
            return new PagoConTarjeta();
        }
        if (medio.equalsIgnoreCase("BILLETERA")) {
            return new PagoConBilletera();
        }
        if (medio.equalsIgnoreCase("PASARELA")) {
            return new PagoConPasarela();
        }
        return null;
    }

    // pasa de Transaccion a CobroResponse
    private CobroResponse convertir(Transaccion t) {
        CobroResponse respuesta = new CobroResponse();
        respuesta.setId(t.getId());
        respuesta.setMedioPago(t.getMedioPago());
        respuesta.setMonto(t.getMonto());
        respuesta.setAprobado(t.isAprobado());
        respuesta.setMensaje(t.getMensaje());
        return respuesta;
    }
}