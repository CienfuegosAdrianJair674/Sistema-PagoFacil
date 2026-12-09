package com.pagofacil.catalogo.controller;

import com.pagofacil.catalogo.dto.ServicioResponse;
import com.pagofacil.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@Tag(name = "Catálogo", description = "Servicios disponibles para pagar")
public class CatalogoController {

    @Autowired
    CatalogoService catalogoService;

    @Operation(summary = "Lista todos los servicios del catálogo")
    @GetMapping("/servicios")
    public List<ServicioResponse> verServicios() {
        return catalogoService.listar();
    }

    @Operation(summary = "Busca un servicio por su id",
            description = "Devuelve 404 si el servicio no existe")
    @GetMapping("/servicios/{id}")
    public ResponseEntity<ServicioResponse> buscarServicio(@PathVariable int id) {
        ServicioResponse servicio = catalogoService.buscar(id);

        if (servicio == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(servicio);
    }
}