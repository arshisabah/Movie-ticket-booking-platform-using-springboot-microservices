package com.bookmyshow.gateway.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Invoked by the gateway's CircuitBreaker filter when a downstream
 * service is unavailable or times out, so the frontend gets a clean,
 * consistent error instead of a raw connection failure.
 */
@RestController
public class FallbackController {

    @RequestMapping(value = "/fallback/{service}", method = {
            RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT,
            RequestMethod.PATCH, RequestMethod.DELETE
    })
    public ResponseEntity<Map<String, Object>> fallback(@PathVariable String service) {
        Map<String, Object> body = Map.of(
                "success", false,
                "message", service + " is temporarily unavailable. Please try again shortly.",
                "errors", java.util.List.of(),
                "timestamp", Instant.now().toString()
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
