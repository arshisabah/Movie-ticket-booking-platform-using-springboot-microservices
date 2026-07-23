CREATE TABLE bookings (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT        NOT NULL,
    show_id          BIGINT        NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    total_amount     DECIMAL(10,2) NOT NULL,
    idempotency_key  VARCHAR(100)  NULL,
    created_at       DATETIME      NOT NULL,
    confirmed_at     DATETIME      NULL,
    version          BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT uq_bookings_idempotency_key UNIQUE (idempotency_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE booking_seats (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id  BIGINT       NOT NULL,
    seat_id     BIGINT       NOT NULL,
    seat_label  VARCHAR(10)  NOT NULL,
    price       DECIMAL(8,2) NOT NULL,
    CONSTRAINT fk_booking_seats_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE payments (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id       BIGINT        NOT NULL,
    amount           DECIMAL(10,2) NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    transaction_ref  VARCHAR(50)   NOT NULL,
    paid_at          DATETIME      NOT NULL,
    version          BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT uq_payments_booking_id UNIQUE (booking_id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_bookings_user_id ON bookings (user_id);
CREATE INDEX idx_bookings_show_id ON bookings (show_id);
CREATE INDEX idx_bookings_status ON bookings (status);
CREATE INDEX idx_booking_seats_booking_id ON booking_seats (booking_id);
