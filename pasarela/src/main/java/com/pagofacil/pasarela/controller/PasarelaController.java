package com.pagofacil.pasarela.controller;

import com.pagofacil.pasarela.dto.CobroRequest;
import com.pagofacil.pasarela.dto.CobroResponse;
import com.pagofacil.pasarela.service.PasarelaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@Tag(name = "Cobros", description = "Procesamiento de cobros")
public class PasarelaController {

    @Autowired
    PasarelaService pasarelaService;

    @Operation(summary = "Procesa un cobro",
            description = "El medio de pago puede ser TARJETA, BILLETERA o PASARELA. "
                    + "La pasarela externa rechaza importes mayores a 10 000. "
                    + "Devuelve 400 si los datos no son válidos.")
    @PostMapping("/cobros")
    public ResponseEntity<Object> procesarCobro(@RequestBody CobroRequest request) {
        CobroResponse respuesta = pasarelaService.procesar(request);

        if (respuesta == null) {
            return ResponseEntity.badRequest()
                    .body("Datos de cobro no validos: el medio debe ser TARJETA, BILLETERA o PASARELA y el monto mayor a 0");
        }
        return ResponseEntity.ok(respuesta);
    }

    @Operation(summary = "Lista el historial de cobros procesados")
    @GetMapping("/cobros")
    public List<CobroResponse> verCobros() {
        return pasarelaService.verHistorial();
    }
}