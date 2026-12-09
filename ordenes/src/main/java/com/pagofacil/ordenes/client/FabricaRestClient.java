package com.pagofacil.ordenes.client;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

public class FabricaRestClient {

    public static RestClient crear(RestClient.Builder builder, String urlBase) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();

        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(httpClient);
        fabrica.setReadTimeout(Duration.ofSeconds(3));

        return builder.clone()
                .baseUrl(urlBase)
                .requestFactory(fabrica)
                .build();
    }
}