package com.bookmyshow.booking.client;

import com.bookmyshow.booking.client.dto.ExternalApiResponse;
import com.bookmyshow.booking.client.dto.SeatClientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Talks to seats-service through Eureka's client-side load balancer: fetches
 * seat details and drives the AVAILABLE -&gt; LOCKED -&gt; BOOKED (or back to
 * AVAILABLE) transitions that back a booking.
 */
@FeignClient(name = "seats-service")
public interface SeatsServiceClient {

    @GetMapping("/api/v1/seats/{id}")
    ExternalApiResponse<SeatClientDto> getSeatById(@PathVariable("id") Long id);

    @PostMapping("/api/v1/seats/{id}/hold")
    ExternalApiResponse<SeatClientDto> holdSeat(@PathVariable("id") Long id);

    @PostMapping("/api/v1/seats/{id}/release")
    ExternalApiResponse<SeatClientDto> releaseSeat(@PathVariable("id") Long id);

    @PostMapping("/api/v1/seats/{id}/confirm")
    ExternalApiResponse<SeatClientDto> confirmSeat(@PathVariable("id") Long id);
}
