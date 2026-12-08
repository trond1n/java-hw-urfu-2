CREATE TABLE podcasts
(
    id    BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL
);

CREATE TABLE podcast_episodes
(
    id             BIGSERIAL PRIMARY KEY,
    podcast_id     BIGINT       NOT NULL REFERENCES podcasts (id) ON DELETE CASCADE,
    episode_number INT          NOT NULL,
    title          VARCHAR(255) NOT NULL,
    audio_url      VARCHAR(500) NOT NULL,
    duration       INT          NOT NULL
);