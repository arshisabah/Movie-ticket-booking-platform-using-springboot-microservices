package com.bookmyshow.shows.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "shows")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "movie_id", nullable = false)
    private Long movieId;

    /** Snapshot of the movie title at creation time, so listings don't need a live Feign call. */
    @Column(name = "movie_title", nullable = false, length = 200)
    private String movieTitle;

    @Column(name = "screen_id", nullable = false)
    private Long screenId;

    /** Snapshot of the screen's theatre name at creation time. */
    @Column(name = "theatre_name", nullable = false, length = 200)
    private String theatreName;

    /** Snapshot of the screen's city at creation time. */
    @Column(nullable = false, length = 100)
    private String city;

    @Column(name = "show_time", nullable = false)
    private LocalDateTime showTime;

    /** showTime + movie duration + screen turnaround buffer; used to detect overlapping shows on the same screen. */
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "base_price", nullable = false, precision = 8, scale = 2)
    private BigDecimal basePrice;

    @Version
    private Long version;
}
