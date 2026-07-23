package com.bookmyshow.gateway.config;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoggingGlobalFilterTest {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    private final LoggingGlobalFilter filter = new LoggingGlobalFilter();

    @Test
    void filter_generatesCorrelationId_andForwardsItOnTheExchangePassedDownstream() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/movies").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());

        filter.filter(exchange, chain).block();

        // This is the crux of the regression: the filter must call
        // chain.filter() with an exchange whose request actually carries
        // the correlation id header, not the original, unmutated exchange.
        ArgumentCaptor<ServerWebExchange> captor = ArgumentCaptor.forClass(ServerWebExchange.class);
        verify(chain).filter(captor.capture());

        String forwardedHeader = captor.getValue().getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER);
        assertThat(forwardedHeader).isNotBlank();

        // Response also carries it back to the client.
        assertThat(exchange.getResponse().getHeaders().getFirst(CORRELATION_ID_HEADER))
                .isEqualTo(forwardedHeader);
    }

    @Test
    void filter_preservesExistingCorrelationId_ratherThanGeneratingANewOne() {
        String existingId = "client-supplied-id-123";
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/movies")
                .header(CORRELATION_ID_HEADER, existingId)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());

        filter.filter(exchange, chain).block();

        ArgumentCaptor<ServerWebExchange> captor = ArgumentCaptor.forClass(ServerWebExchange.class);
        verify(chain).filter(captor.capture());

        assertThat(captor.getValue().getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER))
                .isEqualTo(existingId);
    }

    @Test
    void order_runsFirstAmongGlobalFilters() {
        assertThat(filter.getOrder()).isEqualTo(-1);
    }
}
