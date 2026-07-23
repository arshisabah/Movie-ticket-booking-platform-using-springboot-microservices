package com.bookmyshow.seats.repository;

import com.bookmyshow.seats.entity.Seat;
import com.bookmyshow.seats.entity.SeatCategory;
import com.bookmyshow.seats.entity.SeatStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    boolean existsByShowId(Long showId);

    List<Seat> findByShowIdOrderByRowLabelAscSeatNumberAsc(Long showId);

    /**
     * Filter a show's seats by status and/or category, with pagination and
     * sorting. showId is required; status/category are optional.
     */
    @Query("""
            SELECT s FROM Seat s
            WHERE s.showId = :showId
              AND (:status IS NULL OR s.status = :status)
              AND (:category IS NULL OR s.category = :category)
            """)
    Page<Seat> search(@Param("showId") Long showId,
                       @Param("status") SeatStatus status,
                       @Param("category") SeatCategory category,
                       Pageable pageable);

    /** Seats still LOCKED past the hold-expiry cutoff; released by the scheduled job. */
    List<Seat> findByStatusAndLockedAtBefore(SeatStatus status, LocalDateTime cutoff);
}
