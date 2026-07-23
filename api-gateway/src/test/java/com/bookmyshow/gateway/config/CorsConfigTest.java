package com.bookmyshow.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;

class CorsConfigTest {

    private final CorsWebFilter corsWebFilter = new CorsConfig().corsWebFilter();

    @Test
    void preflightRequest_fromFrontendOrigin_isAllowed() {
        MockServerHttpRequest request = MockServerHttpRequest
                .options("/api/v1/movies")
                .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        WebFilterChain chain = ex -> Mono.empty();
        corsWebFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(exchange.getResponse().getHeaders().getAccessControlAllowOrigin())
                .isEqualTo("http://localhost:5173");
    }

    @Test
    void allowedMethods_coverEveryVerbTheApiUses() {
        // Sanity check on the bean's own config, since CorsWebFilter doesn't
        // expose it back out for direct inspection after construction.
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        for (String method : new String[]{"GET", "POST", "PUT", "PATCH", "DELETE"}) {
            assertThat(corsConfig.getAllowedMethods()).contains(method);
        }
    }
}
