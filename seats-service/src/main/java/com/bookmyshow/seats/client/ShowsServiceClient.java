package com.bookmyshow.seats.client;

import com.bookmyshow.seats.client.dto.ExternalApiResponse;
import com.bookmyshow.seats.client.dto.ShowClientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Talks to shows-service through Eureka's client-side load balancer, so
 * seats-service can look up a show's screenId and basePrice before
 * generating its seat map.
 */
@FeignClient(name = "shows-service")
public interface ShowsServiceClient {

    @GetMapping("/api/v1/shows/{id}")
    ExternalApiResponse<ShowClientDto> getShowById(@PathVariable("id") Long id);
}
