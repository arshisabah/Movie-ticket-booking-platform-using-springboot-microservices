package com.bookmyshow.movies.repository;

import com.bookmyshow.movies.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    /**
     * Search by title (partial, case-insensitive), and optionally filter by
     * genre and/or language. Any parameter left null is ignored, so this one
     * query backs the "search by title, genre and language" requirement.
     */
    @Query("""
            SELECT m FROM Movie m
            WHERE (:title IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
              AND (:genre IS NULL OR LOWER(m.genre) = LOWER(:genre))
              AND (:language IS NULL OR LOWER(m.language) = LOWER(:language))
            """)
    Page<Movie> search(@Param("title") String title,
                        @Param("genre") String genre,
                        @Param("language") String language,
                        Pageable pageable);
}
