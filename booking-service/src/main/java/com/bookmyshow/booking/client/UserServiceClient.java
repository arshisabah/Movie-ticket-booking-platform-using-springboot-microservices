package com.bookmyshow.booking.client;

import com.bookmyshow.booking.client.dto.ExternalApiResponse;
import com.bookmyshow.booking.client.dto.UserClientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Talks to user-service through Eureka's client-side load balancer, so booking-service can validate a userId exists. */
@FeignClient(name = "user-service")
public interface UserServiceClient {

    @GetMapping("/api/v1/users/{id}")
    ExternalApiResponse<UserClientDto> getUserById(@PathVariable("id") Long id);
}
