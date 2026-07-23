package com.bookmyshow.shows.client;

import com.bookmyshow.shows.client.dto.ExternalApiResponse;
import com.bookmyshow.shows.client.dto.ScreenClientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Talks to screens-service through Eureka's client-side load balancer, so
 * shows-service can validate a screenId and pick up its theatre/city before
 * scheduling a show.
 */
@FeignClient(name = "screens-service")
public interface ScreensServiceClient {

    @GetMapping("/api/v1/screens/{id}")
    ExternalApiResponse<ScreenClientDto> getScreenById(@PathVariable("id") Long id);
}
