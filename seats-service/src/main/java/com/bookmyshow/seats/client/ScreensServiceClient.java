package com.bookmyshow.seats.client;

import com.bookmyshow.seats.client.dto.ExternalApiResponse;
import com.bookmyshow.seats.client.dto.ScreenClientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Talks to screens-service through Eureka's client-side load balancer, so
 * seats-service can pick up the screen's total seat count when generating
 * a show's seat map.
 */
@FeignClient(name = "screens-service")
public interface ScreensServiceClient {

    @GetMapping("/api/v1/screens/{id}")
    ExternalApiResponse<ScreenClientDto> getScreenById(@PathVariable("id") Long id);
}
