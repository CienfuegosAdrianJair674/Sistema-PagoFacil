package com.pagofacil.ordenes.client;

import com.pagofacil.ordenes.dto.ServicioCatalogoResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class CatalogoClient {

    private final RestClient restClient;

    public CatalogoClient(@LoadBalanced RestClient.Builder builder,
                          @Value("${servicios.catalogo.url}") String url) {
        this.restClient = FabricaRestClient.crear(builder, url);
    }

    public ServicioCatalogoResponse buscarServicio(int id) {
        try {
            return restClient.get()
                    .uri("/servicios/{id}", id)
                    .retrieve()
                    .body(ServicioCatalogoResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (RestClientException | IllegalStateException e) {
            throw new ServicioNoDisponibleException("catalogo");
        }
    }

    public List<ServicioCatalogoResponse> listarServicios() {
        try {
            return restClient.get()
                    .uri("/servicios")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ServicioCatalogoResponse>>() { });
        } catch (RestClientException | IllegalStateException e) {
            throw new ServicioNoDisponibleException("catalogo");
        }
    }
}