package ru.mediaportal.mediaportal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeRequest;
import ru.mediaportal.mediaportal.dto.PodcastRequest;
import ru.mediaportal.mediaportal.dto.PodcastResponse;
import ru.mediaportal.mediaportal.entity.Podcast;
import ru.mediaportal.mediaportal.entity.PodcastEpisode;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.mapper.PodcastMapper;
import ru.mediaportal.mediaportal.repository.CommentRepository;
import ru.mediaportal.mediaportal.repository.PodcastRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PodcastService {

    private final PodcastRepository podcastRepository;
    private final CommentRepository commentRepository;
    private final PodcastMapper podcastMapper;

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        Podcast podcast = podcastMapper.toEntity(request);
        Podcast savedPodcast = podcastRepository.save(podcast);
        return podcastMapper.toResponse(savedPodcast);
    }

    @Transactional(readOnly = true)
    public PodcastResponse getById(Long id) {
        Podcast podcast = podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с id " + id + " не найден"));
        return podcastMapper.toResponse(podcast);
    }

    @Transactional(readOnly = true)
    public List<PodcastResponse> getAll() {
        return podcastRepository.findAll().stream()
                .map(podcastMapper::toResponse)
                .toList();
    }

    @Transactional
    public PodcastResponse update(Long id, PodcastRequest request) {
        Podcast existingPodcast = podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с id " + id + " не найден"));

        existingPodcast.setTitle(request.title());
        existingPodcast.clearEpisodes();
        if (request.episodes() != null) {
            for (PodcastEpisodeRequest epReq : request.episodes()) {
                existingPodcast.addEpisode(podcastMapper.toEpisodeEntity(epReq));
            }
        }

        Podcast updatedPodcast = podcastRepository.save(existingPodcast);
        return podcastMapper.toResponse(updatedPodcast);
    }

    @Transactional
    public PodcastResponse addEpisode(Long podcastId, PodcastEpisodeRequest episodeRequest) {
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с id " + podcastId + " не найден"));

        PodcastEpisode episode = podcastMapper.toEpisodeEntity(episodeRequest);
        podcast.addEpisode(episode);

        Podcast savedPodcast = podcastRepository.save(podcast);
        return podcastMapper.toResponse(savedPodcast);
    }

    @Transactional
    public void delete(Long id) {
        if (!podcastRepository.existsById(id)) {
            throw new ResourceNotFoundException("Подкаст с id " + id + " не найден");
        }
        podcastRepository.deleteById(id);
        commentRepository.deleteByContentTypeAndContentId("PODCAST", id);
    }
}