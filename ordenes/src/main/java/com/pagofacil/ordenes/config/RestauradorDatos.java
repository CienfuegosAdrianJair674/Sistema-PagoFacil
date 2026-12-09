package com.pagofacil.ordenes.config;

import com.pagofacil.ordenes.service.OrdenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RestauradorDatos implements CommandLineRunner {

    @Autowired
    OrdenService ordenService;

    @Override
    public void run(String... args) {
        ordenService.restaurarDatos();
    }
}