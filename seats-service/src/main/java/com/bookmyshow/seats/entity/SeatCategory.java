package com.bookmyshow.seats.entity;

/**
 * Assigned by row position when a show's seat map is generated: seats closer
 * to the screen are cheaper, seats further back cost more. See
 * {@code SeatServiceImpl#categoryFor} for the exact row-fraction thresholds.
 */
public enum SeatCategory {
    STANDARD, PREMIUM, RECLINER
}
