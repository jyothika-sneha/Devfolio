package org.example.devfolio.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration class for OpenAPI/Swagger documentation.
 * Defines the API metadata and server information for the Swagger UI.
 */
@Configuration
public class OpenAPIConfig {

    /**
     * Configure the OpenAPI bean with API information and server details.
     *
     * @return OpenAPI configuration
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Development Server"),
                        new Server()
                                .url("https://api.devfolio.example.com")
                                .description("Production Server")
                ))
                .info(new Info()
                        .title("Devfolio API")
                        .description("Financial Portfolio Manager - REST API for managing investment holdings")
                        .version("2.0.0")
                        .contact(new Contact()
                                .name("Devfolio Team")
                                .email("support@devfolio.example.com")
                                .url("https://devfolio.example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
