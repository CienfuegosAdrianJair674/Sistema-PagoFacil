package com.pagofacil.ordenes.observer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RegistroActividad implements Observador {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Consumer<String> salida;
    private final List<String> historial = new ArrayList<>();

    public RegistroActividad(Consumer<String> salida) {
        this.salida = salida;
    }

    @Override
    public void actualizar(Sujeto fuente, String evento, String detalle) {
        String linea = "[" + LocalTime.now().format(HORA) + "] " + evento + " - " + detalle;
        historial.add(linea);
        salida.accept(linea);
    }

    public List<String> getHistorial() {
        return historial;
    }
}