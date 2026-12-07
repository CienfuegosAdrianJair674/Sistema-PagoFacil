package com.pagofacil.catalogo.controller;

import com.pagofacil.catalogo.dto.ServicioResponse;
import com.pagofacil.catalogo.service.CatalogoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class CatalogoController {

    @Autowired
    CatalogoService catalogoService;

    @GetMapping("/servicios")
    public List<ServicioResponse> verServicios() {
        return catalogoService.listar();
    }

    @GetMapping("/servicios/{id}")
    public ResponseEntity<ServicioResponse> buscarServicio(@PathVariable int id) {
        ServicioResponse servicio = catalogoService.buscar(id);

        // si no existe devuelvo 404 para que el que llama se entere
        if (servicio == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(servicio);
    }
}