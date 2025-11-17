package com.example.Gestion.de.prestamos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para el microservicio de Gestión de Préstamos.
 * 
 * Documentación disponible en: http://localhost:8083/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Microservicio de Gestión de Préstamos - Biblioteca")
                        .version("1.0.0")
                        .description("API REST para la gestión de préstamos y multas del sistema de biblioteca. " +
                                   "Incluye operaciones para crear préstamos, renovaciones, devoluciones, " +
                                   "gestión de multas y consultas de estado.")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("desarrollo@biblioteca.com")
                                .url("https://biblioteca.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8083")
                                .description("Servidor de Desarrollo - Préstamos"),
                        new Server()
                                .url("https://api.biblioteca.com/prestamos")
                                .description("Servidor de Producción - Préstamos")
                ));
    }
}

