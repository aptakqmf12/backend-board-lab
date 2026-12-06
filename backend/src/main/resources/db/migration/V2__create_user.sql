CREATE TABLE users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    email      VARCHAR(255) NOT NULL,
    password   VARCHAR(100) NOT NULL,
    nickname   VARCHAR(30)  NOT NULL,
    created_at DATETIME(6),
    CONSTRAINT uk_users_email UNIQUE (email)
);

ALTER TABLE post ADD COLUMN author_id BIGINT;
ALTER TABLE post ADD CONSTRAINT fk_post_author FOREIGN KEY (author_id) REFERENCES users (id);