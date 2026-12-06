CREATE TABLE post (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(100)  NOT NULL,
    content    VARCHAR(5000) NOT NULL,
    created_at DATETIME(6),
    updated_at DATETIME(6)
);