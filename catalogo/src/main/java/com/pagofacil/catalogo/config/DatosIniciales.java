package com.pagofacil.catalogo.config;

import com.pagofacil.catalogo.entity.ServicioEntity;
import com.pagofacil.catalogo.repository.ServicioJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    @Autowired
    ServicioJpaRepository jpa;

    @Override
    public void run(String... args) {
        if (jpa.count() > 0) {
            return;
        }

        ServicioEntity luz = jpa.save(crear(1, "Luz", 85.50, "SIMPLE"));
        ServicioEntity agua = jpa.save(crear(2, "Agua", 40.00, "SIMPLE"));
        ServicioEntity internet = jpa.save(crear(3, "Internet", 99.90, "SIMPLE"));

        ServicioEntity hogar = crear(4, "Paquete Hogar", 0, "PAQUETE");
        hogar.getIncluye().add(luz);
        hogar.getIncluye().add(agua);
        hogar.getIncluye().add(internet);
        jpa.save(hogar);

        jpa.save(crear(5, "Impuesto predial anual", 10500.00, "SIMPLE"));
    }

    private ServicioEntity crear(int id, String nombre, double monto, String tipo) {
        ServicioEntity servicio = new ServicioEntity();
        servicio.setId(id);
        servicio.setNombre(nombre);
        servicio.setMonto(monto);
        servicio.setTipo(tipo);
        return servicio;
    }
}