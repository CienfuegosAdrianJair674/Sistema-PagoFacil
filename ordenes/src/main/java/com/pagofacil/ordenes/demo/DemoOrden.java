package com.pagofacil.ordenes.demo;

import com.pagofacil.ordenes.composite.ServicioSimple;
import com.pagofacil.ordenes.model.Carrito;
import com.pagofacil.ordenes.model.CondicionPago;
import com.pagofacil.ordenes.model.OrdenPago;
import com.pagofacil.ordenes.model.ProcesadorCobro;
import com.pagofacil.ordenes.model.ResultadoCobro;
import com.pagofacil.ordenes.observer.EstadisticasRecaudacion;
import com.pagofacil.ordenes.observer.NotificadorCliente;
import com.pagofacil.ordenes.observer.RegistroActividad;
import java.util.Locale;

public class DemoOrden {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        // cobrador de mentira: aprueba hasta 10 000, como la pasarela externa
        ProcesadorCobro cobradorFalso = (monto, moneda, medio) -> {
            if (monto <= 10000) {
                return new ResultadoCobro(true, "Cobro simulado aprobado por " + moneda + " " + String.format("%.2f", monto));
            }
            return new ResultadoCobro(false, "Cobro simulado rechazado");
        };

        // los tres observadores
        RegistroActividad registro = new RegistroActividad(l -> System.out.println("  LOG  " + l.substring(11)));
        NotificadorCliente notificador = new NotificadorCliente(m -> System.out.println("  SMS  " + m));
        EstadisticasRecaudacion stats = new EstadisticasRecaudacion();

        ServicioSimple luz = new ServicioSimple("Luz", 85.50);
        ServicioSimple agua = new ServicioSimple("Agua", 40.00);
        ServicioSimple predial = new ServicioSimple("Impuesto predial anual", 10500.00);

        // ---------- orden 1: flujo normal ----------
        System.out.println("== Orden 1: flujo normal ==");
        Carrito carrito = new Carrito();
        OrdenPago orden = new OrdenPago(carrito, cobradorFalso);
        carrito.agregarObservador(registro);
        orden.agregarObservador(registro);
        orden.agregarObservador(notificador);
        orden.agregarObservador(stats);

        orden.confirmar();              // falla: no hay cliente
        orden.setCliente("Adrian");
        orden.confirmar();              // falla: carrito vacio
        carrito.agregar(luz);
        carrito.agregar(agua);
        carrito.setCondicion(CondicionPago.PUNTUAL);
        orden.confirmar();
        orden.pagar();
        orden.pagar();                  // falla: ya esta pagada
        System.out.println(orden.getRecibo());

        // ---------- orden 2: pago rechazado ----------
        System.out.println("== Orden 2: pago rechazado ==");
        Carrito carrito2 = new Carrito();
        OrdenPago orden2 = new OrdenPago(carrito2, cobradorFalso);
        carrito2.agregarObservador(registro);
        orden2.agregarObservador(registro);
        orden2.agregarObservador(notificador);
        orden2.agregarObservador(stats);

        orden2.setCliente("Maria");
        carrito2.agregar(predial);
        orden2.setMedioPago("PASARELA");
        orden2.confirmar();
        orden2.pagar();                 // rechazado
        orden2.anular();

        System.out.println("== Estadisticas ==");
        System.out.println(stats.resumen("S/"));
    }
}