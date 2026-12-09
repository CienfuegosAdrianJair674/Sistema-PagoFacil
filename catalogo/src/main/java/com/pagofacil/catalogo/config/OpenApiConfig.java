package com.pagofacil.catalogo.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "PagoFácil - Servicio de catálogo",
        version = "1.0.0",
        description = "Lista los servicios que se pueden pagar (luz, agua, internet, paquetes)."))
public class OpenApiConfig {
}