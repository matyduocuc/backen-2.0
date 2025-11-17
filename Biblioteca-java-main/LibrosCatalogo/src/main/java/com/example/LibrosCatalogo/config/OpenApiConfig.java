package com.example.LibrosCatalogo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para el microservicio de Catálogo de Libros.
 * 
 * Documentación disponible en: http://localhost:8082/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Microservicio de Catálogo de Libros - Biblioteca")
                        .version("1.0.0")
                        .description("API REST para la gestión del catálogo de libros de la biblioteca. " +
                                   "Incluye operaciones CRUD para libros, autores, categorías y búsquedas avanzadas. " +
                                   "Permite gestionar el inventario, disponibilidad y metadatos de los libros.")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("desarrollo@biblioteca.com")
                                .url("https://biblioteca.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8082")
                                .description("Servidor de Desarrollo - Catálogo"),
                        new Server()
                                .url("https://api.biblioteca.com/catalogo")
                                .description("Servidor de Producción - Catálogo")
                ));
    }
}