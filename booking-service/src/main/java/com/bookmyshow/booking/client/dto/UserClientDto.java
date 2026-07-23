package com.bookmyshow.booking.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Subset of user-service's {@code UserResponse}. Unknown fields are ignored. */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserClientDto {
    private Long id;
    private String name;
    private String email;
}
