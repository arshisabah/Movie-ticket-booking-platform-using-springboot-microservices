CREATE TABLE screens (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)  NOT NULL,
    theatre_name  VARCHAR(200)  NOT NULL,
    city          VARCHAR(100)  NOT NULL,
    total_seats   INT           NOT NULL,
    screen_type   VARCHAR(20)   NOT NULL,
    version       BIGINT        NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_screens_city ON screens (city);
CREATE INDEX idx_screens_theatre_name ON screens (theatre_name);
CREATE UNIQUE INDEX uq_screens_theatre_screen_name ON screens (theatre_name, name);
