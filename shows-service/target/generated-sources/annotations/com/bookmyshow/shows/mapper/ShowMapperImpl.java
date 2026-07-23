package com.bookmyshow.shows.mapper;

import com.bookmyshow.shows.dto.response.ShowResponse;
import com.bookmyshow.shows.entity.Show;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-23T11:22:10+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class ShowMapperImpl implements ShowMapper {

    @Override
    public ShowResponse toResponse(Show show) {
        if ( show == null ) {
            return null;
        }

        ShowResponse.ShowResponseBuilder showResponse = ShowResponse.builder();

        showResponse.basePrice( show.getBasePrice() );
        showResponse.city( show.getCity() );
        showResponse.endTime( show.getEndTime() );
        showResponse.id( show.getId() );
        showResponse.movieId( show.getMovieId() );
        showResponse.movieTitle( show.getMovieTitle() );
        showResponse.screenId( show.getScreenId() );
        showResponse.showTime( show.getShowTime() );
        showResponse.theatreName( show.getTheatreName() );

        return showResponse.build();
    }
}
