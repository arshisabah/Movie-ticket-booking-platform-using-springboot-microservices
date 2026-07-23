package com.bookmyshow.movies.mapper;

import com.bookmyshow.movies.dto.request.CreateMovieRequest;
import com.bookmyshow.movies.dto.request.UpdateMovieRequest;
import com.bookmyshow.movies.dto.response.MovieResponse;
import com.bookmyshow.movies.entity.Movie;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-23T11:22:00+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class MovieMapperImpl implements MovieMapper {

    @Override
    public Movie toEntity(CreateMovieRequest request) {
        if ( request == null ) {
            return null;
        }

        Movie.MovieBuilder movie = Movie.builder();

        movie.certificate( request.getCertificate() );
        movie.description( request.getDescription() );
        movie.duration( request.getDuration() );
        movie.genre( request.getGenre() );
        movie.language( request.getLanguage() );
        movie.posterUrl( request.getPosterUrl() );
        movie.releaseDate( request.getReleaseDate() );
        movie.title( request.getTitle() );

        return movie.build();
    }

    @Override
    public MovieResponse toResponse(Movie movie) {
        if ( movie == null ) {
            return null;
        }

        MovieResponse.MovieResponseBuilder movieResponse = MovieResponse.builder();

        movieResponse.certificate( movie.getCertificate() );
        movieResponse.description( movie.getDescription() );
        movieResponse.duration( movie.getDuration() );
        movieResponse.genre( movie.getGenre() );
        movieResponse.id( movie.getId() );
        movieResponse.language( movie.getLanguage() );
        movieResponse.posterUrl( movie.getPosterUrl() );
        movieResponse.releaseDate( movie.getReleaseDate() );
        movieResponse.title( movie.getTitle() );

        return movieResponse.build();
    }

    @Override
    public void updateEntityFromRequest(UpdateMovieRequest request, Movie movie) {
        if ( request == null ) {
            return;
        }

        if ( request.getCertificate() != null ) {
            movie.setCertificate( request.getCertificate() );
        }
        if ( request.getDescription() != null ) {
            movie.setDescription( request.getDescription() );
        }
        if ( request.getDuration() != null ) {
            movie.setDuration( request.getDuration() );
        }
        if ( request.getGenre() != null ) {
            movie.setGenre( request.getGenre() );
        }
        if ( request.getLanguage() != null ) {
            movie.setLanguage( request.getLanguage() );
        }
        if ( request.getPosterUrl() != null ) {
            movie.setPosterUrl( request.getPosterUrl() );
        }
        if ( request.getReleaseDate() != null ) {
            movie.setReleaseDate( request.getReleaseDate() );
        }
        if ( request.getTitle() != null ) {
            movie.setTitle( request.getTitle() );
        }
    }
}
