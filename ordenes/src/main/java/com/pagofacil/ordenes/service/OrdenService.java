package com.pagofacil.ordenes.service;

import com.pagofacil.ordenes.client.CatalogoClient;
import com.pagofacil.ordenes.composite.ComponenteServicio;
import com.pagofacil.ordenes.composite.ServicioSimple;
import com.pagofacil.ordenes.dto.AgregarServicioRequest;
import com.pagofacil.ordenes.dto.CondicionRequest;
import com.pagofacil.ordenes.dto.CrearOrdenRequest;
import com.pagofacil.ordenes.dto.MedioPagoRequest;
import com.pagofacil.ordenes.dto.OrdenResponse;
import com.pagofacil.ordenes.dto.ServicioCatalogoResponse;
import com.pagofacil.ordenes.model.Carrito;
import com.pagofacil.ordenes.model.CondicionPago;
import com.pagofacil.ordenes.model.OrdenPago;
import com.pagofacil.ordenes.model.ProcesadorCobro;
import com.pagofacil.ordenes.observer.DetectorOperacionInvalida;
import com.pagofacil.ordenes.observer.EstadisticasRecaudacion;
import com.pagofacil.ordenes.observer.NotificadorCliente;
import com.pagofacil.ordenes.observer.RegistroActividad;
import com.pagofacil.ordenes.repository.OrdenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service
public class OrdenService {

    @Autowired
    OrdenRepository repositorio;

    @Autowired
    CatalogoClient catalogoClient;

    @Autowired
    ProcesadorCobro procesadorCobro;

    private final EstadisticasRecaudacion estadisticas = new EstadisticasRecaudacion();
    private final NotificadorCliente notificador = new NotificadorCliente(mensaje -> System.out.println(mensaje));

    private final Map<Integer, RegistroActividad> bitacoras = new HashMap<>();
    private final Map<Integer, DetectorOperacionInvalida> detectores = new HashMap<>();

    public OrdenResponse crear(CrearOrdenRequest request) {
        if (request.getCliente() == null || request.getCliente().trim().isEmpty()) {
            throw new ErrorNegocio(400, "El nombre del cliente es obligatorio");
        }

        Carrito carrito = new Carrito();
        OrdenPago orden = new OrdenPago(carrito, procesadorCobro);
        orden.setCliente(request.getCliente());
        repositorio.guardar(orden);

        RegistroActividad bitacora = new RegistroActividad(linea -> { });
        DetectorOperacionInvalida detector = new DetectorOperacionInvalida();
        carrito.agregarObservador(bitacora);
        orden.agregarObservador(bitacora);
        orden.agregarObservador(detector);
        orden.agregarObservador(notificador);
        orden.agregarObservador(estadisticas);
        bitacoras.put(orden.getId(), bitacora);
        detectores.put(orden.getId(), detector);

        String medio = request.getMedioPago();
        if (medio != null && !medio.trim().isEmpty()) {
            orden.setMedioPago(validarMedio(medio));
        }

        return convertir(orden);
    }

    public OrdenResponse ver(int id) {
        return convertir(buscarOrden(id));
    }

    public List<ServicioCatalogoResponse> verCatalogo() {
        return catalogoClient.listarServicios();
    }

    public List<OrdenResponse> listar() {
        List<OrdenResponse> lista = new ArrayList<>();
        for (OrdenPago orden : repositorio.buscarTodas()) {
            lista.add(convertir(orden));
        }
        return lista;
    }

    public List<String> actividad(int id) {
        buscarOrden(id);
        return bitacoras.get(id).getHistorial();
    }

    public Map<String, Object> verEstadisticas() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("pagosAprobados", estadisticas.getAprobados());
        datos.put("pagosRechazados", estadisticas.getRechazados());
        datos.put("ordenesAnuladas", estadisticas.getAnuladas());
        datos.put("totalRecaudado", redondear(estadisticas.getRecaudado()));
        return datos;
    }

    public OrdenResponse agregarServicio(int id, AgregarServicioRequest request) {
        OrdenPago orden = buscarOrden(id);
        exigirEditable(orden);

        ServicioCatalogoResponse servicio = catalogoClient.buscarServicio(request.getServicioId());
        if (servicio == null) {
            throw new ErrorNegocio(404, "El servicio " + request.getServicioId() + " no existe en el catálogo");
        }

        orden.getCarrito().agregar(new ServicioSimple(servicio.getNombre(), servicio.getMonto()));
        return convertir(orden);
    }

    public OrdenResponse quitarServicio(int id, int posicion) {
        OrdenPago orden = buscarOrden(id);
        exigirEditable(orden);

        if (posicion < 0 || posicion >= orden.getCarrito().getItems().size()) {
            throw new ErrorNegocio(404, "No hay ningún servicio en la posición " + posicion);
        }

        orden.getCarrito().quitar(posicion);
        return convertir(orden);
    }

    public OrdenResponse cambiarCondicion(int id, CondicionRequest request) {
        OrdenPago orden = buscarOrden(id);
        exigirEditable(orden);

        CondicionPago condicion;
        try {
            condicion = CondicionPago.valueOf(request.getCondicion().trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ErrorNegocio(400, "Condición no válida: use NINGUNA, PUNTUAL o MORA");
        }

        orden.getCarrito().setCondicion(condicion);
        return convertir(orden);
    }

    public OrdenResponse cambiarMedioPago(int id, MedioPagoRequest request) {
        OrdenPago orden = buscarOrden(id);

        if (orden.getEstado().esFinal()) {
            throw new ErrorNegocio(409, "La orden está " + orden.getEstado().getNombre() + " y ya no admite cambios");
        }

        orden.setMedioPago(validarMedio(request.getMedioPago()));
        return convertir(orden);
    }

    public OrdenResponse confirmar(int id) {
        return ejecutar(id, OrdenPago::confirmar);
    }

    public OrdenResponse pagar(int id) {
        return ejecutar(id, OrdenPago::pagar);
    }

    public OrdenResponse editar(int id) {
        return ejecutar(id, OrdenPago::editar);
    }

    public OrdenResponse anular(int id) {
        return ejecutar(id, OrdenPago::anular);
    }

    private OrdenResponse ejecutar(int id, Consumer<OrdenPago> accion) {
        OrdenPago orden = buscarOrden(id);
        DetectorOperacionInvalida detector = detectores.get(id);

        detector.limpiar();
        accion.accept(orden);

        if (detector.hayError()) {
            throw new ErrorNegocio(409, detector.getMensaje());
        }
        return convertir(orden);
    }

    private OrdenPago buscarOrden(int id) {
        OrdenPago orden = repositorio.buscarPorId(id);
        if (orden == null) {
            throw new ErrorNegocio(404, "No existe la orden " + id);
        }
        return orden;
    }

    private void exigirEditable(OrdenPago orden) {
        if (!orden.getEstado().permiteEdicion()) {
            throw new ErrorNegocio(409, "La orden está " + orden.getEstado().getNombre()
                    + " y no se puede modificar; use editar primero");
        }
    }

    private String validarMedio(String medio) {
        if (medio != null) {
            String m = medio.trim().toUpperCase();
            if (m.equals("TARJETA") || m.equals("BILLETERA") || m.equals("PASARELA")) {
                return m;
            }
        }
        throw new ErrorNegocio(400, "Medio de pago no válido: use TARJETA, BILLETERA o PASARELA");
    }

    private OrdenResponse convertir(OrdenPago orden) {
        OrdenResponse respuesta = new OrdenResponse();
        respuesta.setId(orden.getId());
        respuesta.setCliente(orden.getCliente());
        respuesta.setEstado(orden.getEstado().getNombre());
        respuesta.setMedioPago(orden.getMedioPago());
        respuesta.setCondicion(orden.getCarrito().getCondicion().name());

        List<String> nombres = new ArrayList<>();
        for (ComponenteServicio s : orden.getCarrito().getItems()) {
            nombres.add(s.getNombre());
        }
        respuesta.setServicios(nombres);

        respuesta.setMontoBase(redondear(orden.getCarrito().montoBase()));
        respuesta.setTotal(redondear(orden.getCarrito().total()));

        if (orden.getRecibo() != null) {
            respuesta.setRecibo(orden.getRecibo().getNumero());
        }
        return respuesta;
    }

    private double redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}