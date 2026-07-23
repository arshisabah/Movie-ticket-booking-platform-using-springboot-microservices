package com.bookmyshow.shows.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI showsServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shows Service API")
                        .description("Show scheduling: links a movie to a screen at a showtime, validated via Feign calls to Movies and Screens")
                        .version("v1.0.0")
                        .contact(new Contact().name("BookMyShow Platform Team")));
    }
}
