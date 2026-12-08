CREATE TABLE videos
(
    id       BIGSERIAL PRIMARY KEY,
    title    VARCHAR(255) NOT NULL,
    url      VARCHAR(500) NOT NULL,
    duration INT          NOT NULL
);