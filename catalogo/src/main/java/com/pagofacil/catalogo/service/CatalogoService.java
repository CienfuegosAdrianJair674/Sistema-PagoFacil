package com.pagofacil.catalogo.service;

import com.pagofacil.catalogo.dto.ServicioResponse;
import com.pagofacil.catalogo.model.ComponenteServicio;
import com.pagofacil.catalogo.model.PaqueteServicios;
import com.pagofacil.catalogo.repository.CatalogoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CatalogoService {

    @Autowired
    CatalogoRepository repositorio;

    public List<ServicioResponse> listar() {
        List<ServicioResponse> lista = new ArrayList<>();
        for (Map.Entry<Integer, ComponenteServicio> par : repositorio.buscarTodos().entrySet()) {
            lista.add(convertir(par.getKey(), par.getValue()));
        }
        return lista;
    }

    public ServicioResponse buscar(int id) {
        ComponenteServicio componente = repositorio.buscarPorId(id);
        if (componente == null) {
            return null;
        }
        return convertir(id, componente);
    }

    // pasa de ComponenteServicio a ServicioResponse
    private ServicioResponse convertir(int id, ComponenteServicio componente) {
        ServicioResponse respuesta = new ServicioResponse();
        respuesta.setId(id);
        respuesta.setNombre(componente.getNombre());
        respuesta.setMonto(componente.calcularMonto());

        List<String> nombres = new ArrayList<>();
        if (componente instanceof PaqueteServicios) {
            respuesta.setTipo("PAQUETE");
            PaqueteServicios paquete = (PaqueteServicios) componente;
            for (ComponenteServicio hijo : paquete.getHijos()) {
                nombres.add(hijo.getNombre());
            }
        } else {
            respuesta.setTipo("SIMPLE");
        }
        respuesta.setIncluye(nombres);

        return respuesta;
    }
}