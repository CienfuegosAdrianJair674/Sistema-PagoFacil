package com.pagofacil.ordenes.client;

import com.pagofacil.ordenes.dto.CobroPasarelaRequest;
import com.pagofacil.ordenes.dto.CobroPasarelaResponse;
import com.pagofacil.ordenes.model.ProcesadorCobro;
import com.pagofacil.ordenes.model.ResultadoCobro;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PasarelaClient implements ProcesadorCobro {

    private final RestClient restClient;

    public PasarelaClient(@Value("${servicios.pasarela.url}") String url) {
        this.restClient = FabricaRestClient.crear(url);
    }

    @Override
    public ResultadoCobro cobrar(double monto, String moneda, String medioPago) {
        CobroPasarelaRequest pedido = new CobroPasarelaRequest();
        pedido.setMedioPago(medioPago);
        pedido.setMonto(monto);
        pedido.setMoneda(moneda);

        try {
            CobroPasarelaResponse respuesta = restClient.post()
                    .uri("/cobros")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(pedido)
                    .retrieve()
                    .body(CobroPasarelaResponse.class);
            return new ResultadoCobro(respuesta.isAprobado(), respuesta.getMensaje());
        } catch (HttpClientErrorException e) {
            return new ResultadoCobro(false, "La pasarela no acepto los datos del cobro");
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("pasarela");
        }
    }
}