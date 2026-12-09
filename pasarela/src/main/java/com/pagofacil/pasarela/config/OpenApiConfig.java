package com.pagofacil.pasarela.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "PagoFácil - Servicio de pasarela",
        version = "1.0.0",
        description = "Procesa los cobros con tarjeta, billetera digital o pasarela externa."))
public class OpenApiConfig {
}