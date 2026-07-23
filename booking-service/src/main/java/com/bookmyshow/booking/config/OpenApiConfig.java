package com.bookmyshow.booking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookingServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Booking Service API")
                        .description("Validates user/show/seats via Feign, holds seats, simulates payment, and confirms or releases the hold accordingly")
                        .version("v1.0.0")
                        .contact(new Contact().name("BookMyShow Platform Team")));
    }
}
