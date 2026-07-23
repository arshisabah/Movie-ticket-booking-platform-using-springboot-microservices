package com.bookmyshow.shows.client;

import com.bookmyshow.shows.client.dto.ExternalApiResponse;
import com.bookmyshow.shows.client.dto.MovieClientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Talks to movies-service through Eureka's client-side load balancer
 * ("movies-service" resolves to lb://movies-service, same as the gateway's
 * routing), so shows-service can validate a movieId before scheduling a show.
 */
@FeignClient(name = "movies-service")
public interface MoviesServiceClient {

    @GetMapping("/api/v1/movies/{id}")
    ExternalApiResponse<MovieClientDto> getMovieById(@PathVariable("id") Long id);
}
