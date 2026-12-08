package com.pagofacil.ordenes.repository;

import com.pagofacil.ordenes.model.OrdenPago;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class OrdenRepository {

    private Map<Integer, OrdenPago> ordenes = new LinkedHashMap<>();
    private int contador = 1;

    public OrdenPago guardar(OrdenPago orden) {
        orden.setId(contador);
        ordenes.put(contador, orden);
        contador++;
        return orden;
    }

    public OrdenPago buscarPorId(int id) {
        return ordenes.get(id);
    }

    public List<OrdenPago> buscarTodas() {
        return new ArrayList<>(ordenes.values());
    }
}