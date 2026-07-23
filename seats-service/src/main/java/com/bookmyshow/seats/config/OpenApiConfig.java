package com.bookmyshow.seats.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI seatsServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Seats Service API")
                        .description("Generates a show's seat map from its screen layout (via Feign), and holds/confirms/releases individual seats with optimistic locking")
                        .version("v1.0.0")
                        .contact(new Contact().name("BookMyShow Platform Team")));
    }
}
