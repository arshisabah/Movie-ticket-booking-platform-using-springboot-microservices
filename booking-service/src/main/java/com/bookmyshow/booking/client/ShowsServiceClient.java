package com.bookmyshow.booking.client;

import com.bookmyshow.booking.client.dto.ExternalApiResponse;
import com.bookmyshow.booking.client.dto.ShowClientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Talks to shows-service through Eureka's client-side load balancer, so booking-service can validate a showId exists. */
@FeignClient(name = "shows-service")
public interface ShowsServiceClient {

    @GetMapping("/api/v1/shows/{id}")
    ExternalApiResponse<ShowClientDto> getShowById(@PathVariable("id") Long id);
}
