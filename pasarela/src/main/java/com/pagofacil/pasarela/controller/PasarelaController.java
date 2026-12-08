package com.pagofacil.pasarela.controller;

import com.pagofacil.pasarela.dto.CobroRequest;
import com.pagofacil.pasarela.dto.CobroResponse;
import com.pagofacil.pasarela.service.PasarelaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class PasarelaController {

    @Autowired
    PasarelaService pasarelaService;

    @PostMapping("/cobros")
    public ResponseEntity<Object> procesarCobro(@RequestBody CobroRequest request) {
        CobroResponse respuesta = pasarelaService.procesar(request);

        // si es null los datos estaban mal
        if (respuesta == null) {
            return ResponseEntity.badRequest()
                    .body("Datos de cobro no validos: el medio debe ser TARJETA, BILLETERA o PASARELA y el monto mayor a 0");
        }
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/cobros")
    public List<CobroResponse> verCobros() {
        return pasarelaService.verHistorial();
    }
}