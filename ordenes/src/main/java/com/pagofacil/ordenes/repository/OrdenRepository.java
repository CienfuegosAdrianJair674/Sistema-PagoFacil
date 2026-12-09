package com.pagofacil.ordenes.repository;

import com.pagofacil.ordenes.builder.Recibo;
import com.pagofacil.ordenes.composite.ComponenteServicio;
import com.pagofacil.ordenes.composite.ServicioSimple;
import com.pagofacil.ordenes.entity.ItemEmbebido;
import com.pagofacil.ordenes.entity.OrdenEntity;
import com.pagofacil.ordenes.entity.ReciboEmbebido;
import com.pagofacil.ordenes.model.Carrito;
import com.pagofacil.ordenes.model.CondicionPago;
import com.pagofacil.ordenes.model.OrdenPago;
import com.pagofacil.ordenes.model.ProcesadorCobro;
import com.pagofacil.ordenes.state.EstadoAnulada;
import com.pagofacil.ordenes.state.EstadoBorrador;
import com.pagofacil.ordenes.state.EstadoConfirmada;
import com.pagofacil.ordenes.state.EstadoOrden;
import com.pagofacil.ordenes.state.EstadoPagada;
import com.pagofacil.ordenes.state.EstadoRechazada;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrdenRepository {

    @Autowired
    OrdenJpaRepository jpa;

    // la orden reconstruida necesita saber quien cobra
    @Autowired
    ProcesadorCobro procesadorCobro;

    public OrdenPago guardar(OrdenPago orden, List<String> actividad) {
        OrdenEntity guardada = jpa.save(aEntidad(orden, actividad));
        orden.setId(guardada.getId());
        return orden;
    }

    public OrdenPago buscarPorId(int id) {
        Optional<OrdenEntity> entidad = jpa.findById(id);
        if (entidad.isEmpty()) {
            return null;
        }
        return aDominio(entidad.get());
    }

    public List<OrdenPago> buscarTodas() {
        List<OrdenPago> ordenes = new ArrayList<>();
        for (OrdenEntity entidad : jpa.findAllByOrderByIdAsc()) {
            ordenes.add(aDominio(entidad));
        }
        return ordenes;
    }

    public List<String> buscarActividad(int id) {
        Optional<OrdenEntity> entidad = jpa.findById(id);
        if (entidad.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(entidad.get().getActividad());
    }

    private OrdenEntity aEntidad(OrdenPago orden, List<String> actividad) {
        OrdenEntity entidad = new OrdenEntity();
        entidad.setId(orden.getId());
        entidad.setCliente(orden.getCliente());
        entidad.setEstado(orden.getEstado().getNombre());
        entidad.setMedioPago(orden.getMedioPago());
        entidad.setCondicion(orden.getCarrito().getCondicion().name());

        List<ItemEmbebido> items = new ArrayList<>();
        for (ComponenteServicio servicio : orden.getCarrito().getItems()) {
            ItemEmbebido item = new ItemEmbebido();
            item.setNombre(servicio.getNombre());
            item.setMonto(servicio.calcularMonto());
            items.add(item);
        }
        entidad.setServicios(items);

        if (orden.getRecibo() != null) {
            Recibo r = orden.getRecibo();
            ReciboEmbebido datos = new ReciboEmbebido();
            datos.setReciboNumero(r.getNumero());
            datos.setReciboCliente(r.getCliente());
            datos.setReciboServicios(r.getServicios());
            datos.setReciboMontoBase(r.getMontoBase());
            datos.setReciboTotal(r.getTotal());
            datos.setReciboMedioPago(r.getMedioPago());
            datos.setReciboMoneda(r.getMoneda());
            entidad.setRecibo(datos);
        }

        entidad.setActividad(new ArrayList<>(actividad));
        return entidad;
    }

    private OrdenPago aDominio(OrdenEntity entidad) {
        Carrito carrito = new Carrito();
        for (ItemEmbebido item : entidad.getServicios()) {
            carrito.agregar(new ServicioSimple(item.getNombre(), item.getMonto()));
        }
        carrito.setCondicion(CondicionPago.valueOf(entidad.getCondicion()));

        OrdenPago orden = new OrdenPago(carrito, procesadorCobro);
        orden.setId(entidad.getId());
        orden.setCliente(entidad.getCliente());
        orden.setMedioPago(entidad.getMedioPago());
        orden.cambiarEstado(estadoDesde(entidad.getEstado()));

        ReciboEmbebido datos = entidad.getRecibo();
        if (datos != null && datos.getReciboNumero() != null) {
            orden.setRecibo(new Recibo(datos.getReciboNumero(), datos.getReciboCliente(),
                    datos.getReciboServicios(), datos.getReciboMontoBase(),
                    datos.getReciboTotal(), datos.getReciboMedioPago(), datos.getReciboMoneda()));
        }
        return orden;
    }

    private EstadoOrden estadoDesde(String nombre) {
        switch (nombre) {
            case "Confirmada":
                return new EstadoConfirmada();
            case "Pagada":
                return new EstadoPagada();
            case "Rechazada":
                return new EstadoRechazada();
            case "Anulada":
                return new EstadoAnulada();
            default:
                return new EstadoBorrador();
        }
    }
}