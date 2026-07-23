package com.bookmyshow.movies.mapper;

import com.bookmyshow.movies.dto.request.CreateMovieRequest;
import com.bookmyshow.movies.dto.request.UpdateMovieRequest;
import com.bookmyshow.movies.dto.response.MovieResponse;
import com.bookmyshow.movies.entity.Movie;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface MovieMapper {

    Movie toEntity(CreateMovieRequest request);

    MovieResponse toResponse(Movie movie);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdateMovieRequest request, @MappingTarget Movie movie);
}
