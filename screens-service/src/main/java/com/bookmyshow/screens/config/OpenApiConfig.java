package com.bookmyshow.screens.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI screensServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Screens Service API")
                        .description("CRUD for cinema screens (theatre name, city, capacity, screen type)")
                        .version("v1.0.0")
                        .contact(new Contact().name("BookMyShow Platform Team")));
    }
}
