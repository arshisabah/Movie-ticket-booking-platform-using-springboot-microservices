CREATE TABLE seats (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    show_id      BIGINT        NOT NULL,
    seat_label   VARCHAR(10)   NOT NULL,
    row_label    VARCHAR(5)    NOT NULL,
    seat_number  INT           NOT NULL,
    category     VARCHAR(20)   NOT NULL,
    price        DECIMAL(8,2)  NOT NULL,
    status       VARCHAR(20)   NOT NULL,
    locked_at    DATETIME      NULL,
    version      BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT uq_seats_show_label UNIQUE (show_id, seat_label)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_seats_show_id ON seats (show_id);
CREATE INDEX idx_seats_show_status ON seats (show_id, status);
CREATE INDEX idx_seats_status_locked_at ON seats (status, locked_at);
