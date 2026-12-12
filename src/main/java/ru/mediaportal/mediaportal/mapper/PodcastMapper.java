package ru.mediaportal.mediaportal.mapper;

import org.springframework.stereotype.Component;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeRequest;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeResponse;
import ru.mediaportal.mediaportal.dto.PodcastRequest;
import ru.mediaportal.mediaportal.dto.PodcastResponse;
import ru.mediaportal.mediaportal.entity.Podcast;
import ru.mediaportal.mediaportal.entity.PodcastEpisode;

import java.util.Comparator;
import java.util.List;

@Component
public class PodcastMapper {

    public Podcast toEntity(PodcastRequest request) {
        Podcast podcast = new Podcast();
        podcast.setTitle(request.title());
        if (request.episodes() != null) {
            for (PodcastEpisodeRequest epReq : request.episodes()) {
                podcast.addEpisode(toEpisodeEntity(epReq));
            }
        }
        return podcast;
    }

    public PodcastEpisode toEpisodeEntity(PodcastEpisodeRequest request) {
        PodcastEpisode episode = new PodcastEpisode();
        episode.setEpisodeNumber(request.episodeNumber());
        episode.setTitle(request.title());
        episode.setAudioUrl(request.audioUrl());
        episode.setDuration(request.duration());
        return episode;
    }

    public PodcastResponse toResponse(Podcast podcast) {
        List<PodcastEpisodeResponse> episodeResponses = podcast.getEpisodes().stream()
                .sorted(Comparator.comparingInt(PodcastEpisode::getEpisodeNumber))
                .map(this::toEpisodeResponse)
                .toList();
        return new PodcastResponse(
                podcast.getId(),
                podcast.getTitle(),
                episodeResponses
        );
    }

    public PodcastEpisodeResponse toEpisodeResponse(PodcastEpisode episode) {
        return new PodcastEpisodeResponse(
                episode.getId(),
                episode.getEpisodeNumber(),
                episode.getTitle(),
                episode.getAudioUrl(),
                episode.getDuration()
        );
    }
}