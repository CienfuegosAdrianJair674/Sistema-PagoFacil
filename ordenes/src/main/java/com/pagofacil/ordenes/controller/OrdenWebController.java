package com.pagofacil.ordenes.controller;

import com.pagofacil.ordenes.client.ServicioNoDisponibleException;
import com.pagofacil.ordenes.dto.AgregarServicioRequest;
import com.pagofacil.ordenes.dto.CondicionRequest;
import com.pagofacil.ordenes.dto.CrearOrdenRequest;
import com.pagofacil.ordenes.dto.MedioPagoRequest;
import com.pagofacil.ordenes.dto.OrdenResponse;
import com.pagofacil.ordenes.dto.ServicioCatalogoResponse;
import com.pagofacil.ordenes.service.ErrorNegocio;
import com.pagofacil.ordenes.service.OrdenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import io.swagger.v3.oas.annotations.Hidden;

import java.util.ArrayList;
import java.util.function.Supplier;

@Hidden
@Controller
public class OrdenWebController {

    @Autowired
    OrdenService ordenService;

    @GetMapping("/")
    public String inicio() {
        return "redirect:/web/ordenes";
    }

    @GetMapping("/web/ordenes")
    public String verOrdenes(Model model) {
        model.addAttribute("ordenes", ordenService.listar());
        model.addAttribute("nuevaOrden", new CrearOrdenRequest());
        return "ordenes";
    }

    @PostMapping("/web/ordenes")
    public String crearOrden(@ModelAttribute("nuevaOrden") CrearOrdenRequest nuevaOrden,
                             RedirectAttributes mensajes) {
        try {
            OrdenResponse creada = ordenService.crear(nuevaOrden);
            return "redirect:/web/ordenes/" + creada.getId();
        } catch (ErrorNegocio e) {
            mensajes.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/web/ordenes";
        }
    }

    @GetMapping("/web/ordenes/{id}")
    public String verOrden(@PathVariable int id, Model model, RedirectAttributes mensajes) {
        try {
            model.addAttribute("orden", ordenService.ver(id));
            model.addAttribute("actividad", ordenService.actividad(id));
        } catch (ErrorNegocio e) {
            mensajes.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/web/ordenes";
        }

        try {
            model.addAttribute("catalogo", ordenService.verCatalogo());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("catalogo", new ArrayList<ServicioCatalogoResponse>());
            model.addAttribute("avisoCatalogo", e.getMessage());
        }
        return "orden";
    }

    @PostMapping("/web/ordenes/{id}/servicios")
    public String agregarServicio(@PathVariable int id, @RequestParam int servicioId,
                                  RedirectAttributes mensajes) {
        AgregarServicioRequest request = new AgregarServicioRequest();
        request.setServicioId(servicioId);
        return ejecutar(id, mensajes, () -> ordenService.agregarServicio(id, request));
    }

    @PostMapping("/web/ordenes/{id}/servicios/{posicion}/quitar")
    public String quitarServicio(@PathVariable int id, @PathVariable int posicion,
                                 RedirectAttributes mensajes) {
        return ejecutar(id, mensajes, () -> ordenService.quitarServicio(id, posicion));
    }

    @PostMapping("/web/ordenes/{id}/condicion")
    public String cambiarCondicion(@PathVariable int id, @RequestParam String condicion,
                                   RedirectAttributes mensajes) {
        CondicionRequest request = new CondicionRequest();
        request.setCondicion(condicion);
        return ejecutar(id, mensajes, () -> ordenService.cambiarCondicion(id, request));
    }

    @PostMapping("/web/ordenes/{id}/medio-pago")
    public String cambiarMedioPago(@PathVariable int id, @RequestParam String medioPago,
                                   RedirectAttributes mensajes) {
        MedioPagoRequest request = new MedioPagoRequest();
        request.setMedioPago(medioPago);
        return ejecutar(id, mensajes, () -> ordenService.cambiarMedioPago(id, request));
    }

    @PostMapping("/web/ordenes/{id}/confirmar")
    public String confirmar(@PathVariable int id, RedirectAttributes mensajes) {
        return ejecutar(id, mensajes, () -> ordenService.confirmar(id));
    }

    @PostMapping("/web/ordenes/{id}/pagar")
    public String pagar(@PathVariable int id, RedirectAttributes mensajes) {
        return ejecutar(id, mensajes, () -> ordenService.pagar(id));
    }

    @PostMapping("/web/ordenes/{id}/editar")
    public String editar(@PathVariable int id, RedirectAttributes mensajes) {
        return ejecutar(id, mensajes, () -> ordenService.editar(id));
    }

    @PostMapping("/web/ordenes/{id}/anular")
    public String anular(@PathVariable int id, RedirectAttributes mensajes) {
        return ejecutar(id, mensajes, () -> ordenService.anular(id));
    }

    private String ejecutar(int id, RedirectAttributes mensajes, Supplier<OrdenResponse> accion) {
        try {
            OrdenResponse resultado = accion.get();
            if (resultado.getEstado().equals("Rechazada")) {
                mensajes.addFlashAttribute("mensajeError",
                        "El pago fue rechazado. Puede cambiar el medio de pago y reintentar.");
            } else {
                mensajes.addFlashAttribute("mensajeOk", "Listo. Estado de la orden: " + resultado.getEstado());
            }
        } catch (ErrorNegocio | ServicioNoDisponibleException e) {
            mensajes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/web/ordenes/" + id;
    }
}