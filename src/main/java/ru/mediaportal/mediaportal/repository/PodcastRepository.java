package ru.mediaportal.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.mediaportal.entity.Podcast;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
}