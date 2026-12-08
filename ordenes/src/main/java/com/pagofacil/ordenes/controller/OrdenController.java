package com.pagofacil.ordenes.controller;

import com.pagofacil.ordenes.client.ServicioNoDisponibleException;
import com.pagofacil.ordenes.dto.AgregarServicioRequest;
import com.pagofacil.ordenes.dto.CondicionRequest;
import com.pagofacil.ordenes.dto.CrearOrdenRequest;
import com.pagofacil.ordenes.dto.MedioPagoRequest;
import com.pagofacil.ordenes.dto.OrdenResponse;
import com.pagofacil.ordenes.service.ErrorNegocio;
import com.pagofacil.ordenes.service.OrdenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ordenes")
public class OrdenController {

    @Autowired
    OrdenService ordenService;

    @PostMapping
    public ResponseEntity<OrdenResponse> crearOrden(@RequestBody CrearOrdenRequest request) {
        OrdenResponse creada = ordenService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping
    public List<OrdenResponse> verOrdenes() {
        return ordenService.listar();
    }

    @GetMapping("/estadisticas")
    public Map<String, Object> verEstadisticas() {
        return ordenService.verEstadisticas();
    }

    @GetMapping("/{id}")
    public OrdenResponse verOrden(@PathVariable int id) {
        return ordenService.ver(id);
    }

    @GetMapping("/{id}/actividad")
    public List<String> verActividad(@PathVariable int id) {
        return ordenService.actividad(id);
    }

    @PostMapping("/{id}/servicios")
    public OrdenResponse agregarServicio(@PathVariable int id, @RequestBody AgregarServicioRequest request) {
        return ordenService.agregarServicio(id, request);
    }

    @DeleteMapping("/{id}/servicios/{posicion}")
    public OrdenResponse quitarServicio(@PathVariable int id, @PathVariable int posicion) {
        return ordenService.quitarServicio(id, posicion);
    }

    @PutMapping("/{id}/condicion")
    public OrdenResponse cambiarCondicion(@PathVariable int id, @RequestBody CondicionRequest request) {
        return ordenService.cambiarCondicion(id, request);
    }

    @PutMapping("/{id}/medio-pago")
    public OrdenResponse cambiarMedioPago(@PathVariable int id, @RequestBody MedioPagoRequest request) {
        return ordenService.cambiarMedioPago(id, request);
    }

    @PostMapping("/{id}/confirmar")
    public OrdenResponse confirmar(@PathVariable int id) {
        return ordenService.confirmar(id);
    }

    @PostMapping("/{id}/pagar")
    public OrdenResponse pagar(@PathVariable int id) {
        return ordenService.pagar(id);
    }

    @PostMapping("/{id}/editar")
    public OrdenResponse editar(@PathVariable int id) {
        return ordenService.editar(id);
    }

    @PostMapping("/{id}/anular")
    public OrdenResponse anular(@PathVariable int id) {
        return ordenService.anular(id);
    }

    @ExceptionHandler(ErrorNegocio.class)
    public ResponseEntity<String> manejarErrorNegocio(ErrorNegocio e) {
        return ResponseEntity.status(e.getCodigo()).body(e.getMessage());
    }

    @ExceptionHandler(ServicioNoDisponibleException.class)
    public ResponseEntity<String> manejarServicioCaido(ServicioNoDisponibleException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(e.getMessage());
    }
}