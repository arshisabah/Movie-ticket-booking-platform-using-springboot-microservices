package com.bookmyshow.screens.mapper;

import com.bookmyshow.screens.dto.request.CreateScreenRequest;
import com.bookmyshow.screens.dto.request.UpdateScreenRequest;
import com.bookmyshow.screens.dto.response.ScreenResponse;
import com.bookmyshow.screens.entity.Screen;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-23T11:22:04+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class ScreenMapperImpl implements ScreenMapper {

    @Override
    public Screen toEntity(CreateScreenRequest request) {
        if ( request == null ) {
            return null;
        }

        Screen.ScreenBuilder screen = Screen.builder();

        screen.city( request.getCity() );
        screen.name( request.getName() );
        screen.screenType( request.getScreenType() );
        screen.theatreName( request.getTheatreName() );
        screen.totalSeats( request.getTotalSeats() );

        return screen.build();
    }

    @Override
    public ScreenResponse toResponse(Screen screen) {
        if ( screen == null ) {
            return null;
        }

        ScreenResponse.ScreenResponseBuilder screenResponse = ScreenResponse.builder();

        screenResponse.city( screen.getCity() );
        screenResponse.id( screen.getId() );
        screenResponse.name( screen.getName() );
        screenResponse.screenType( screen.getScreenType() );
        screenResponse.theatreName( screen.getTheatreName() );
        screenResponse.totalSeats( screen.getTotalSeats() );

        return screenResponse.build();
    }

    @Override
    public void updateEntityFromRequest(UpdateScreenRequest request, Screen screen) {
        if ( request == null ) {
            return;
        }

        if ( request.getCity() != null ) {
            screen.setCity( request.getCity() );
        }
        if ( request.getName() != null ) {
            screen.setName( request.getName() );
        }
        if ( request.getScreenType() != null ) {
            screen.setScreenType( request.getScreenType() );
        }
        if ( request.getTheatreName() != null ) {
            screen.setTheatreName( request.getTheatreName() );
        }
        if ( request.getTotalSeats() != null ) {
            screen.setTotalSeats( request.getTotalSeats() );
        }
    }
}
