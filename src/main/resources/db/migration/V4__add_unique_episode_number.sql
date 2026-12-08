ALTER TABLE podcast_episodes
    ADD CONSTRAINT uq_podcast_episode_number UNIQUE (podcast_id, episode_number);