package com.bookmyshow.booking.repository;

import com.bookmyshow.booking.entity.Booking;
import com.bookmyshow.booking.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByIdempotencyKey(String idempotencyKey);

    /** Filter bookings by user and/or show and/or status, with pagination and sorting. All filters optional. */
    @Query("""
            SELECT b FROM Booking b
            WHERE (:userId IS NULL OR b.userId = :userId)
              AND (:showId IS NULL OR b.showId = :showId)
              AND (:status IS NULL OR b.status = :status)
            """)
    Page<Booking> search(@Param("userId") Long userId,
                          @Param("showId") Long showId,
                          @Param("status") BookingStatus status,
                          Pageable pageable);
}
