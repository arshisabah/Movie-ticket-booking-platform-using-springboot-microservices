CREATE TABLE movies (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(200)  NOT NULL,
    language     VARCHAR(50)   NOT NULL,
    genre        VARCHAR(50)   NOT NULL,
    duration     INT           NOT NULL,
    certificate  VARCHAR(10)   NOT NULL,
    release_date DATE          NOT NULL,
    description  VARCHAR(2000),
    poster_url   VARCHAR(500),
    version      BIGINT        NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_movies_title ON movies (title);
CREATE INDEX idx_movies_genre ON movies (genre);
CREATE INDEX idx_movies_language ON movies (language);
