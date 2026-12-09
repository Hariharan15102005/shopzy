package com.shopzy.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger configuration for SHOPZY REST APIs.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shopzyOpenApi(@Value("${app.version:0.1.0-phase1}") String appVersion) {
        return new OpenAPI()
                .info(new Info()
                        .title("SHOPZY E-Commerce API")
                        .description("Modular Monolith REST API for SHOPZY — Everything You Need, All in One Place.")
                        .version(appVersion)
                        .contact(new Contact().name("SHOPZY Engineering")));
    }
}
