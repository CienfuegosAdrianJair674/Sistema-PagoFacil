package com.pagofacil.ordenes.observer;

import com.pagofacil.ordenes.model.OrdenPago;

public class EstadisticasRecaudacion implements Observador {

    private int aprobados;
    private int rechazados;
    private int anuladas;
    private double recaudado;

    @Override
    public void actualizar(Sujeto fuente, String evento, String detalle) {
        if (!(fuente instanceof OrdenPago)) {
            return;
        }
        OrdenPago orden = (OrdenPago) fuente;
        switch (evento) {
            case Eventos.PAGO_APROBADO:
                aprobados++;
                recaudado += orden.getRecibo().getTotal();
                break;
            case Eventos.PAGO_RECHAZADO:
                rechazados++;
                break;
            case Eventos.ORDEN_ANULADA:
                anuladas++;
                break;
            default:
                break;
        }
    }

    public void restaurar(int aprobados, int rechazados, int anuladas, double recaudado) {
        this.aprobados = aprobados;
        this.rechazados = rechazados;
        this.anuladas = anuladas;
        this.recaudado = recaudado;
    }

    public int getAprobados() { return aprobados; }
    public int getRechazados() { return rechazados; }
    public int getAnuladas() { return anuladas; }
    public double getRecaudado() { return recaudado; }

    public String resumen(String moneda) {
        return "Pagos aprobados : " + aprobados + "\n"
                + "Pagos rechazados: " + rechazados + "\n"
                + "Órdenes anuladas: " + anuladas + "\n"
                + "Total recaudado : " + moneda + " " + String.format("%.2f", recaudado);
    }
}