package com.bookmyshow.screens.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "screens")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Screen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** e.g. "Screen 1", "Audi 3". Unique per theatre, not globally. */
    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "theatre_name", nullable = false, length = 200)
    private String theatreName;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    @Enumerated(EnumType.STRING)
    @Column(name = "screen_type", nullable = false, length = 20)
    private ScreenType screenType;

    @Version
    private Long version;
}
