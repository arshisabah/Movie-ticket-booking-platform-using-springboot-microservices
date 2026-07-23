package com.bookmyshow.user.mapper;

import com.bookmyshow.user.dto.request.UpdateUserRequest;
import com.bookmyshow.user.dto.response.UserResponse;
import com.bookmyshow.user.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-23T11:22:12+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserResponse toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponse.UserResponseBuilder userResponse = UserResponse.builder();

        userResponse.city( user.getCity() );
        userResponse.createdAt( user.getCreatedAt() );
        userResponse.email( user.getEmail() );
        userResponse.id( user.getId() );
        userResponse.name( user.getName() );
        userResponse.phone( user.getPhone() );

        return userResponse.build();
    }

    @Override
    public void updateEntityFromRequest(UpdateUserRequest request, User user) {
        if ( request == null ) {
            return;
        }

        if ( request.getCity() != null ) {
            user.setCity( request.getCity() );
        }
        if ( request.getName() != null ) {
            user.setName( request.getName() );
        }
        if ( request.getPhone() != null ) {
            user.setPhone( request.getPhone() );
        }
    }
}
