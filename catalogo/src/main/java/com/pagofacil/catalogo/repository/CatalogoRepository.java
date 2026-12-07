package com.pagofacil.catalogo.repository;

import com.pagofacil.catalogo.model.ComponenteServicio;
import com.pagofacil.catalogo.model.PaqueteServicios;
import com.pagofacil.catalogo.model.ServicioSimple;
import org.springframework.stereotype.Repository;
import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class CatalogoRepository {

    // aqui estan todos los servicios, la clave es el id
    private Map<Integer, ComponenteServicio> servicios = new LinkedHashMap<>();

    public CatalogoRepository() {
        ServicioSimple luz = new ServicioSimple("Luz", 85.50);
        ServicioSimple agua = new ServicioSimple("Agua", 40.00);
        ServicioSimple internet = new ServicioSimple("Internet", 99.90);

        PaqueteServicios hogar = new PaqueteServicios("Paquete Hogar");
        hogar.agregar(luz);
        hogar.agregar(agua);
        hogar.agregar(internet);

        // importe alto para probar el rechazo de la pasarela (mas de 10 000)
        ServicioSimple predial = new ServicioSimple("Impuesto predial anual", 10500.00);

        servicios.put(1, luz);
        servicios.put(2, agua);
        servicios.put(3, internet);
        servicios.put(4, hogar);
        servicios.put(5, predial);
    }

    public Map<Integer, ComponenteServicio> buscarTodos() {
        return servicios;
    }

    public ComponenteServicio buscarPorId(int id) {
        return servicios.get(id);
    }
}