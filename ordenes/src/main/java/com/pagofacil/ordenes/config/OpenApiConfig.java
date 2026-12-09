package com.pagofacil.ordenes.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "PagoFácil - Servicio de órdenes",
        version = "1.0.0",
        description = "Gestiona las órdenes de pago. Consulta el catálogo y cobra a través de la pasarela."))
public class OpenApiConfig {
}