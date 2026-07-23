CREATE TABLE users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(150)  NOT NULL,
    phone       VARCHAR(15)   NOT NULL,
    password    VARCHAR(255)  NOT NULL,
    city        VARCHAR(100),
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version     BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_users_city ON users (city);
