package ru.mediaportal.mediaportal.dto;

public record PodcastEpisodeResponse(
        Long id,
        Integer episodeNumber,
        String title,
        String audioUrl,
        Integer duration
) {
}