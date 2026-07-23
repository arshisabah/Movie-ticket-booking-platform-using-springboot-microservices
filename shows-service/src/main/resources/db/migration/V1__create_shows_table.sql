CREATE TABLE shows (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id      BIGINT        NOT NULL,
    movie_title   VARCHAR(200)  NOT NULL,
    screen_id     BIGINT        NOT NULL,
    theatre_name  VARCHAR(200)  NOT NULL,
    city          VARCHAR(100)  NOT NULL,
    show_time     DATETIME      NOT NULL,
    end_time      DATETIME      NOT NULL,
    base_price    DECIMAL(8,2)  NOT NULL,
    version       BIGINT        NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_shows_movie_id ON shows (movie_id);
CREATE INDEX idx_shows_screen_id ON shows (screen_id);
CREATE INDEX idx_shows_city ON shows (city);
CREATE INDEX idx_shows_show_time ON shows (show_time);
CREATE INDEX idx_shows_screen_window ON shows (screen_id, show_time, end_time);
