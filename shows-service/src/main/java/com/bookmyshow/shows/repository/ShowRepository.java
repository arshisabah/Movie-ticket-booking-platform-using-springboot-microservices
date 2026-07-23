package com.bookmyshow.shows.repository;

import com.bookmyshow.shows.entity.Show;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {

    /**
     * Search by movie, screen and/or city, optionally restricted to a single
     * calendar day. Any parameter left null is ignored.
     */
    @Query("""
            SELECT s FROM Show s
            WHERE (:movieId IS NULL OR s.movieId = :movieId)
              AND (:screenId IS NULL OR s.screenId = :screenId)
              AND (:city IS NULL OR LOWER(s.city) = LOWER(:city))
              AND (:dayStart IS NULL OR s.showTime >= :dayStart)
              AND (:dayEnd IS NULL OR s.showTime < :dayEnd)
            """)
    Page<Show> search(@Param("movieId") Long movieId,
                       @Param("screenId") Long screenId,
                       @Param("city") String city,
                       @Param("dayStart") LocalDateTime dayStart,
                       @Param("dayEnd") LocalDateTime dayEnd,
                       Pageable pageable);

    /**
     * Shows on the given screen whose [showTime, endTime) window overlaps
     * the candidate [newStart, newEnd) window. Used to reject double-booking
     * a screen. excludeShowId is used on update so a show doesn't collide
     * with itself.
     */
    @Query("""
            SELECT s FROM Show s
            WHERE s.screenId = :screenId
              AND (:excludeShowId IS NULL OR s.id <> :excludeShowId)
              AND s.showTime < :newEnd
              AND s.endTime > :newStart
            """)
    List<Show> findOverlapping(@Param("screenId") Long screenId,
                                @Param("newStart") LocalDateTime newStart,
                                @Param("newEnd") LocalDateTime newEnd,
                                @Param("excludeShowId") Long excludeShowId);
}
