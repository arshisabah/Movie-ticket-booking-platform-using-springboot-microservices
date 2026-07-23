package com.bookmyshow.screens.repository;

import com.bookmyshow.screens.entity.Screen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, Long> {

    /**
     * Search by theatre name (partial, case-insensitive), and optionally
     * filter by city and/or screen type. Any parameter left null is ignored.
     */
    @Query("""
            SELECT s FROM Screen s
            WHERE (:theatreName IS NULL OR LOWER(s.theatreName) LIKE LOWER(CONCAT('%', :theatreName, '%')))
              AND (:city IS NULL OR LOWER(s.city) = LOWER(:city))
              AND (:screenType IS NULL OR s.screenType = :screenType)
            """)
    Page<Screen> search(@Param("theatreName") String theatreName,
                         @Param("city") String city,
                         @Param("screenType") com.bookmyshow.screens.entity.ScreenType screenType,
                         Pageable pageable);

    boolean existsByTheatreNameIgnoreCaseAndNameIgnoreCase(String theatreName, String name);
}
