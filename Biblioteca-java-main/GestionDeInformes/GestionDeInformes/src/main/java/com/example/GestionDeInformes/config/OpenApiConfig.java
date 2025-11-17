package com.example.GestionDeInformes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para el microservicio de Gestión de Informes.
 * 
 * Este microservicio genera informes combinando datos de:
 * - Usuarios (biblioteca_usuarios)
 * - Préstamos (ms_prestamos)
 * - Libros (biblioteca_catalogo)
 * 
 * Documentación disponible en: http://localhost:8084/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Microservicio de Gestión de Informes - Biblioteca")
                        .version("1.0.0")
                        .description("API REST para la generación de informes y estadísticas del sistema de biblioteca. " +
                                   "Combina datos de los microservicios de Usuarios, Préstamos y Libros para generar " +
                                   "resúmenes, estadísticas y reportes consolidados.")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("desarrollo@biblioteca.com")
                                .url("https://biblioteca.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8084")
                                .description("Servidor de Desarrollo - Informes"),
                        new Server()
                                .url("https://api.biblioteca.com/informes")
                                .description("Servidor de Producción - Informes")
                ));
    }
}

