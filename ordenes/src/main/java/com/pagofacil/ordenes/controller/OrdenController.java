package com.pagofacil.ordenes.controller;

import com.pagofacil.ordenes.client.ServicioNoDisponibleException;
import com.pagofacil.ordenes.dto.AgregarServicioRequest;
import com.pagofacil.ordenes.dto.CondicionRequest;
import com.pagofacil.ordenes.dto.CrearOrdenRequest;
import com.pagofacil.ordenes.dto.MedioPagoRequest;
import com.pagofacil.ordenes.dto.OrdenResponse;
import com.pagofacil.ordenes.service.ErrorNegocio;
import com.pagofacil.ordenes.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ordenes")
@Tag(name = "Órdenes", description = "Crear, editar, confirmar y pagar órdenes")
public class OrdenController {

    @Autowired
    OrdenService ordenService;

    @Operation(summary = "Crea una orden nueva",
            description = "El medio de pago es opcional (por defecto TARJETA). Devuelve 400 si falta el cliente.")
    @PostMapping
    public ResponseEntity<OrdenResponse> crearOrden(@RequestBody CrearOrdenRequest request) {
        OrdenResponse creada = ordenService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @Operation(summary = "Lista todas las órdenes")
    @GetMapping
    public List<OrdenResponse> verOrdenes() {
        return ordenService.listar();
    }

    @Operation(summary = "Estadísticas de pagos (calculadas por un Observer)")
    @GetMapping("/estadisticas")
    public Map<String, Object> verEstadisticas() {
        return ordenService.verEstadisticas();
    }

    @Operation(summary = "Busca una orden por su id", description = "Devuelve 404 si no existe")
    @GetMapping("/{id}")
    public OrdenResponse verOrden(@PathVariable int id) {
        return ordenService.ver(id);
    }

    @Operation(summary = "Historial de eventos de la orden (registrado por un Observer)")
    @GetMapping("/{id}/actividad")
    public List<String> verActividad(@PathVariable int id) {
        return ordenService.actividad(id);
    }

    @Operation(summary = "Agrega un servicio del catálogo a la orden",
            description = "Consulta al servicio de catálogo. 404 si el servicio no existe, "
                    + "409 si la orden no está en Borrador, 503 si el catálogo no responde.")
    @PostMapping("/{id}/servicios")
    public OrdenResponse agregarServicio(@PathVariable int id, @RequestBody AgregarServicioRequest request) {
        return ordenService.agregarServicio(id, request);
    }

    @Operation(summary = "Quita un servicio de la orden por su posición (empieza en 0)")
    @DeleteMapping("/{id}/servicios/{posicion}")
    public OrdenResponse quitarServicio(@PathVariable int id, @PathVariable int posicion) {
        return ordenService.quitarServicio(id, posicion);
    }

    @Operation(summary = "Cambia la condición de pago",
            description = "NINGUNA, PUNTUAL (descuento) o MORA (recargo). Solo en estado Borrador.")
    @PutMapping("/{id}/condicion")
    public OrdenResponse cambiarCondicion(@PathVariable int id, @RequestBody CondicionRequest request) {
        return ordenService.cambiarCondicion(id, request);
    }

    @Operation(summary = "Cambia el medio de pago",
            description = "TARJETA, BILLETERA o PASARELA. Se puede cambiar también tras un rechazo.")
    @PutMapping("/{id}/medio-pago")
    public OrdenResponse cambiarMedioPago(@PathVariable int id, @RequestBody MedioPagoRequest request) {
        return ordenService.cambiarMedioPago(id, request);
    }

    @Operation(summary = "Confirma la orden (Borrador a Confirmada)")
    @PostMapping("/{id}/confirmar")
    public OrdenResponse confirmar(@PathVariable int id) {
        return ordenService.confirmar(id);
    }

    @Operation(summary = "Paga la orden llamando a la pasarela",
            description = "Pasa a Pagada o a Rechazada. 409 si el estado no lo permite, "
                    + "503 si la pasarela no responde (la orden se mantiene sin cambios).")
    @PostMapping("/{id}/pagar")
    public OrdenResponse pagar(@PathVariable int id) {
        return ordenService.pagar(id);
    }

    @Operation(summary = "Vuelve la orden a Borrador para editarla")
    @PostMapping("/{id}/editar")
    public OrdenResponse editar(@PathVariable int id) {
        return ordenService.editar(id);
    }

    @Operation(summary = "Anula la orden")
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