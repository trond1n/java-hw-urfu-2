package ru.mediaportal.mediaportal.dto;

import java.util.List;

public record PodcastResponse(
        Long id,
        String title,
        List<PodcastEpisodeResponse> episodes
) {
}