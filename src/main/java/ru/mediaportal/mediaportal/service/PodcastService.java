package ru.mediaportal.mediaportal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeRequest;
import ru.mediaportal.mediaportal.dto.PodcastRequest;
import ru.mediaportal.mediaportal.dto.PodcastResponse;
import ru.mediaportal.mediaportal.entity.Podcast;
import ru.mediaportal.mediaportal.entity.PodcastEpisode;
import ru.mediaportal.mediaportal.exception.ConflictException;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.mapper.PodcastMapper;
import ru.mediaportal.mediaportal.repository.CommentRepository;
import ru.mediaportal.mediaportal.repository.PodcastRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PodcastService {

    private final PodcastRepository podcastRepository;
    private final CommentRepository commentRepository;
    private final PodcastMapper podcastMapper;

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        checkEpisodeNumbersUnique(request.episodes());
        Podcast podcast = podcastMapper.toEntity(request);
        Podcast savedPodcast = podcastRepository.save(podcast);
        return podcastMapper.toResponse(savedPodcast);
    }

    @Transactional(readOnly = true)
    public PodcastResponse getById(Long id) {
        return podcastMapper.toResponse(findPodcastOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<PodcastResponse> getAll() {
        return podcastRepository.findAll().stream()
                .map(podcastMapper::toResponse)
                .toList();
    }

    @Transactional
    public PodcastResponse update(Long id, PodcastRequest request) {
        Podcast existingPodcast = findPodcastOrThrow(id);
        List<PodcastEpisodeRequest> episodes = request.episodes();
        checkEpisodeNumbersUnique(episodes);

        existingPodcast.setTitle(request.title());
        if (!existingPodcast.getEpisodes().isEmpty()) {
            existingPodcast.clearEpisodes();
            if (episodes != null && !episodes.isEmpty()) {
                // Удаляем старые строки до вставки: номера эпизодов могут совпадать.
                podcastRepository.flush();
            }
        }
        if (episodes != null) {
            for (PodcastEpisodeRequest epReq : episodes) {
                existingPodcast.addEpisode(podcastMapper.toEpisodeEntity(epReq));
            }
        }

        Podcast updatedPodcast = podcastRepository.save(existingPodcast);
        return podcastMapper.toResponse(updatedPodcast);
    }

    @Transactional
    public PodcastResponse addEpisode(Long podcastId, PodcastEpisodeRequest episodeRequest) {
        Podcast podcast = findPodcastOrThrow(podcastId);
        Integer episodeNumber = episodeRequest.episodeNumber();
        if (podcast.getEpisodes().stream().anyMatch(episode -> episode.getEpisodeNumber().equals(episodeNumber))) {
            throw new ConflictException("Эпизод с номером " + episodeNumber
                    + " уже есть в подкасте с id " + podcastId);
        }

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

    private Podcast findPodcastOrThrow(Long id) {
        return podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с id " + id + " не найден"));
    }

    private void checkEpisodeNumbersUnique(List<PodcastEpisodeRequest> episodes) {
        if (episodes == null || episodes.size() < 2) {
            return;
        }
        Set<Integer> seenNumbers = new HashSet<>();
        for (PodcastEpisodeRequest episode : episodes) {
            if (!seenNumbers.add(episode.episodeNumber())) {
                throw new ConflictException("Номер эпизода " + episode.episodeNumber() + " повторяется в запросе");
            }
        }
    }
}