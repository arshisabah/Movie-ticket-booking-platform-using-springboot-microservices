package com.bookmyshow.booking.dto.response;

import com.bookmyshow.booking.entity.BookingStatus;
import com.bookmyshow.booking.entity.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private Long id;
    private Long userId;
    private Long showId;
    private BookingStatus status;
    private BigDecimal totalAmount;
    private String idempotencyKey;
    private List<BookingSeatResponse> seats;
    private PaymentStatus paymentStatus;
    private String transactionRef;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;
}
