package com.udea.inventario.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de la documentación OpenAPI / Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI inventarioOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API Sistema de Inventarios - UdeA")
                .description("Gestión de activos fijos por responsable: carga de Control de Bienes, "
                        + "solicitudes de traslado/reintegro y cruce automático de propiedad.")
                .version("1.0.0")
                .contact(new Contact().name("División de Servicios Logísticos").email("logistica@udea.edu.co"))
                .license(new License().name("Uso interno UdeA")));
    }
}
