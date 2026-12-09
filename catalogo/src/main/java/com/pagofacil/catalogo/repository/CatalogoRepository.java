package com.pagofacil.catalogo.repository;

import com.pagofacil.catalogo.entity.ServicioEntity;
import com.pagofacil.catalogo.model.ComponenteServicio;
import com.pagofacil.catalogo.model.PaqueteServicios;
import com.pagofacil.catalogo.model.ServicioSimple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class CatalogoRepository {

    @Autowired
    ServicioJpaRepository jpa;

    public Map<Integer, ComponenteServicio> buscarTodos() {
        Map<Integer, ComponenteServicio> servicios = new LinkedHashMap<>();
        for (ServicioEntity entidad : jpa.findAllByOrderByIdAsc()) {
            servicios.put(entidad.getId(), convertir(entidad));
        }
        return servicios;
    }

    public ComponenteServicio buscarPorId(int id) {
        Optional<ServicioEntity> entidad = jpa.findById(id);
        if (entidad.isEmpty()) {
            return null;
        }
        return convertir(entidad.get());
    }

    // pasa de una fila de la tabla a un objeto del Composite
    private ComponenteServicio convertir(ServicioEntity entidad) {
        if (entidad.getTipo().equals("PAQUETE")) {
            PaqueteServicios paquete = new PaqueteServicios(entidad.getNombre());
            for (ServicioEntity hijo : entidad.getIncluye()) {
                paquete.agregar(convertir(hijo));
            }
            return paquete;
        }
        return new ServicioSimple(entidad.getNombre(), entidad.getMonto());
    }
}