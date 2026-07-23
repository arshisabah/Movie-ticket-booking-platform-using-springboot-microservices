package com.bookmyshow.gateway.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.springframework.test.web.reactive.server.WebTestClient.bindToController;

/**
 * Regression coverage for the step-7 integration-pass fix: Spring Cloud
 * Gateway's forward:/fallback/{service} preserves the caller's original
 * HTTP method, so every verb used by the platform's routes must resolve
 * here, not just GET. Bound directly to the controller (no Spring context)
 * so this stays fast and isolated from gateway/Eureka autoconfiguration.
 */
class FallbackControllerTest {

    private final WebTestClient client = bindToController(new FallbackController()).build();

    @ParameterizedTest
    @ValueSource(strings = {"GET", "POST", "PUT", "PATCH", "DELETE"})
    void fallback_returns503WithCleanBody_forEveryHttpMethodUsedByGatewayRoutes(String method) {
        client.method(HttpMethod.valueOf(method))
                .uri("/fallback/booking-service")
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.message").value(org.hamcrest.Matchers.containsString("booking-service"));
    }

    @Test
    void fallback_includesTimestamp_forClientSideRetryBackoffLogic() {
        client.get().uri("/fallback/user-service")
                .exchange()
                .expectBody()
                .jsonPath("$.timestamp").exists();
    }
}
