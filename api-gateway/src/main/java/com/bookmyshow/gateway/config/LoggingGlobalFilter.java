package com.bookmyshow.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Logs every request/response that flows through the gateway, along with
 * a correlation id, so calls can be traced end to end across services.
 */
@Slf4j
@Component
public class LoggingGlobalFilter implements GlobalFilter, Ordered {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String correlationId = exchange.getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = java.util.UUID.randomUUID().toString();
        }
        final String finalCorrelationId = correlationId;

        Instant start = Instant.now();
        log.info("[{}] --> {} {}", finalCorrelationId,
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI());

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(builder -> builder.header(CORRELATION_ID_HEADER, finalCorrelationId))
                .build();
        mutatedExchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, finalCorrelationId);

        return chain.filter(mutatedExchange).doFinally(signal -> {
            long tookMs = java.time.Duration.between(start, Instant.now()).toMillis();
            log.info("[{}] <-- {} ({} ms)", finalCorrelationId,
                    exchange.getResponse().getStatusCode(), tookMs);
        });
    }

    @Override
    public int getOrder() {
        return -1; // run first among global filters
    }
}
