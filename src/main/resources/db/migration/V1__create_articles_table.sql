CREATE TABLE articles
(
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(255) NOT NULL,
    content      TEXT         NOT NULL,
    author       VARCHAR(255) NOT NULL,
    published_at TIMESTAMP    NOT NULL
);
