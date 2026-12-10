package com.pagofacil.ordenes.service;

import com.pagofacil.ordenes.builder.ReciboServicioBuilder;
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

    private static class OrdenActiva {
        OrdenPago orden;
        RegistroActividad bitacora;
        DetectorOperacionInvalida detector;
    }

    public OrdenResponse crear(CrearOrdenRequest request) {
        if (request.getCliente() == null || request.getCliente().trim().isEmpty()) {
            throw new ErrorNegocio(400, "El nombre del cliente es obligatorio");
        }

        OrdenPago orden = new OrdenPago(new Carrito(), procesadorCobro);
        orden.setCliente(request.getCliente());
        OrdenActiva activa = conectar(orden, new ArrayList<>());

        String medio = request.getMedioPago();
        if (medio != null && !medio.trim().isEmpty()) {
            orden.setMedioPago(validarMedio(medio));
        }

        guardar(activa);
        return convertir(orden);
    }

    public OrdenResponse ver(int id) {
        return convertir(buscarOrden(id));
    }

    public List<OrdenResponse> listar() {
        List<OrdenResponse> lista = new ArrayList<>();
        for (OrdenPago orden : repositorio.buscarTodas()) {
            lista.add(convertir(orden));
        }
        return lista;
    }

    public List<ServicioCatalogoResponse> verCatalogo() {
        return catalogoClient.listarServicios();
    }

    public List<String> actividad(int id) {
        buscarOrden(id);
        return repositorio.buscarActividad(id);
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
        OrdenActiva activa = cargar(id);
        exigirEditable(activa.orden);

        ServicioCatalogoResponse servicio = catalogoClient.buscarServicio(request.getServicioId());
        if (servicio == null) {
            throw new ErrorNegocio(404, "El servicio " + request.getServicioId() + " no existe en el catálogo");
        }

        activa.orden.getCarrito().agregar(new ServicioSimple(servicio.getNombre(), servicio.getMonto()));
        guardar(activa);
        return convertir(activa.orden);
    }

    public OrdenResponse quitarServicio(int id, int posicion) {
        OrdenActiva activa = cargar(id);
        exigirEditable(activa.orden);

        if (posicion < 0 || posicion >= activa.orden.getCarrito().getItems().size()) {
            throw new ErrorNegocio(404, "No hay ningún servicio en la posición " + posicion);
        }

        activa.orden.getCarrito().quitar(posicion);
        guardar(activa);
        return convertir(activa.orden);
    }

    public OrdenResponse cambiarCondicion(int id, CondicionRequest request) {
        OrdenActiva activa = cargar(id);
        exigirEditable(activa.orden);

        CondicionPago condicion;
        try {
            condicion = CondicionPago.valueOf(request.getCondicion().trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ErrorNegocio(400, "Condición no válida: use NINGUNA, PUNTUAL o MORA");
        }

        activa.orden.getCarrito().setCondicion(condicion);
        guardar(activa);
        return convertir(activa.orden);
    }

    public OrdenResponse cambiarMedioPago(int id, MedioPagoRequest request) {
        OrdenActiva activa = cargar(id);

        if (activa.orden.getEstado().esFinal()) {
            throw new ErrorNegocio(409, "La orden está " + activa.orden.getEstado().getNombre()
                    + " y ya no admite cambios");
        }

        activa.orden.setMedioPago(validarMedio(request.getMedioPago()));
        guardar(activa);
        return convertir(activa.orden);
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
        OrdenActiva activa = cargar(id);

        activa.detector.limpiar();
        accion.accept(activa.orden);
        guardar(activa);

        if (activa.detector.hayError()) {
            throw new ErrorNegocio(409, activa.detector.getMensaje());
        }
        return convertir(activa.orden);
    }

    public void restaurarDatos() {
        int ultimoRecibo = 0;
        int aprobados = 0;
        int rechazados = 0;
        int anuladas = 0;
        double recaudado = 0;

        for (OrdenPago orden : repositorio.buscarTodas()) {
            if (orden.getRecibo() != null) {
                ultimoRecibo = Math.max(ultimoRecibo, numeroDeRecibo(orden.getRecibo().getNumero()));
                if (orden.getEstado().getNombre().equals("Pagada")) {
                    recaudado += orden.getRecibo().getTotal();
                }
            }
            for (String linea : repositorio.buscarActividad(orden.getId())) {
                if (linea.contains("] PAGO_APROBADO - ")) {
                    aprobados++;
                } else if (linea.contains("] PAGO_RECHAZADO - ")) {
                    rechazados++;
                } else if (linea.contains("] ORDEN_ANULADA - ")) {
                    anuladas++;
                }
            }
        }

        ReciboServicioBuilder.fijarContador(ultimoRecibo);
        estadisticas.restaurar(aprobados, rechazados, anuladas, recaudado);
    }

    private int numeroDeRecibo(String numero) {
        try {
            return Integer.parseInt(numero.substring(2));
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private OrdenPago buscarOrden(int id) {
        OrdenPago orden = repositorio.buscarPorId(id);
        if (orden == null) {
            throw new ErrorNegocio(404, "No existe la orden " + id);
        }
        return orden;
    }

    private OrdenActiva cargar(int id) {
        OrdenPago orden = buscarOrden(id);
        return conectar(orden, repositorio.buscarActividad(id));
    }

    private OrdenActiva conectar(OrdenPago orden, List<String> actividadPrevia) {
        OrdenActiva activa = new OrdenActiva();
        activa.orden = orden;
        activa.bitacora = new RegistroActividad(linea -> { });
        activa.bitacora.getHistorial().addAll(actividadPrevia);
        activa.detector = new DetectorOperacionInvalida();

        orden.getCarrito().agregarObservador(activa.bitacora);
        orden.agregarObservador(activa.bitacora);
        orden.agregarObservador(activa.detector);
        orden.agregarObservador(notificador);
        orden.agregarObservador(estadisticas);
        return activa;
    }

    private void guardar(OrdenActiva activa) {
        repositorio.guardar(activa.orden, activa.bitacora.getHistorial());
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
        List<Double> montos = new ArrayList<>();
        for (ComponenteServicio s : orden.getCarrito().getItems()) {
            nombres.add(s.getNombre());
            montos.add(redondear(s.calcularMonto()));
        }
        respuesta.setServicios(nombres);
        respuesta.setMontos(montos);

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