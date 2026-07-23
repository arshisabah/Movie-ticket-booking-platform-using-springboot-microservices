package com.bookmyshow.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.test.context.ActiveProfiles;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ApiGatewayApplicationTests {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void contextLoads() {
        // Confirms application.yml (including the routes and resilience4j
        // blocks) is syntactically valid and every bean wires up cleanly.
    }

    @Test
    void everyBackendService_hasARouteDefined() {
        List<Route> routes = Flux.from(routeLocator.getRoutes()).collectList().block();
        Set<String> routeIds = routes.stream().map(Route::getId).collect(Collectors.toSet());

        assertThat(routeIds).containsExactlyInAnyOrder(
                "user-service", "movies-service", "screens-service",
                "shows-service", "seats-service", "booking-service"
        );
    }
}
