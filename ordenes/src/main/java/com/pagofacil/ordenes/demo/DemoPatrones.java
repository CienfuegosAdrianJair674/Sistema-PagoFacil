package com.pagofacil.ordenes.demo;

import com.pagofacil.ordenes.builder.Recibo;
import com.pagofacil.ordenes.builder.ReciboDirector;
import com.pagofacil.ordenes.builder.ReciboServicioBuilder;
import com.pagofacil.ordenes.composite.ComponenteServicio;
import com.pagofacil.ordenes.composite.PaqueteServicios;
import com.pagofacil.ordenes.composite.ServicioSimple;
import com.pagofacil.ordenes.decorator.DescuentoPuntualidad;
import com.pagofacil.ordenes.decorator.RecargoMora;
import java.util.Locale;

public class DemoPatrones {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        ServicioSimple luz = new ServicioSimple("Luz", 85.50);
        ServicioSimple agua = new ServicioSimple("Agua", 40.00);
        ServicioSimple internet = new ServicioSimple("Internet", 99.90);

        PaqueteServicios hogar = new PaqueteServicios("Paquete Hogar");
        hogar.agregar(luz);
        hogar.agregar(agua);
        hogar.agregar(internet);
        hogar.mostrarDetalle("");

        ComponenteServicio sinAjuste = hogar;
        ComponenteServicio conDescuento = new DescuentoPuntualidad(hogar);
        ComponenteServicio conMora = new RecargoMora(hogar);
        System.out.println(sinAjuste.getNombre() + " -> " + String.format("%.2f", sinAjuste.calcularMonto()));
        System.out.println(conDescuento.getNombre() + " -> " + String.format("%.2f", conDescuento.calcularMonto()));
        System.out.println(conMora.getNombre() + " -> " + String.format("%.2f", conMora.calcularMonto()));

        ReciboDirector director = new ReciboDirector(new ReciboServicioBuilder());
        Recibo recibo = director.construirRecibo("Adrian", conDescuento, hogar.calcularMonto(), "TARJETA");
        System.out.println(recibo);
    }
}