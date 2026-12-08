package ru.mediaportal.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.mediaportal.entity.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {
}