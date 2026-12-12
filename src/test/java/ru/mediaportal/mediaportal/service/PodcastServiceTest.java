package ru.mediaportal.mediaportal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeRequest;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeResponse;
import ru.mediaportal.mediaportal.dto.PodcastRequest;
import ru.mediaportal.mediaportal.dto.PodcastResponse;
import ru.mediaportal.mediaportal.entity.Podcast;
import ru.mediaportal.mediaportal.entity.PodcastEpisode;
import ru.mediaportal.mediaportal.exception.ConflictException;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.mapper.PodcastMapper;
import ru.mediaportal.mediaportal.repository.PodcastRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PodcastServiceTest {

    @Mock
    private PodcastRepository podcastRepository;

    @Mock
    private PodcastMapper podcastMapper;

    @InjectMocks
    private PodcastService podcastService;

    @Test
    void create_ShouldSaveAndReturnPodcastResponse() {
        // Arrange
        PodcastRequest request = new PodcastRequest("Подкаст", List.of());
        Podcast entity = new Podcast();
        Podcast saved = new Podcast();
        saved.setId(1L);
        PodcastResponse expected = new PodcastResponse(1L, "Подкаст", List.of());

        when(podcastMapper.toEntity(request)).thenReturn(entity);
        when(podcastRepository.save(entity)).thenReturn(saved);
        when(podcastMapper.toResponse(saved)).thenReturn(expected);

        // Act
        PodcastResponse actual = podcastService.create(request);

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    void addEpisode_WhenPodcastExists_ShouldAddEpisodeAndSave() {
        // Arrange
        Podcast podcast = new Podcast();
        podcast.setId(1L);
        podcast.setTitle("Подкаст");

        PodcastEpisodeRequest epRequest = new PodcastEpisodeRequest(1, "Выпуск 1", "https://example.com/1.mp3", 600);
        PodcastEpisode episode = new PodcastEpisode();
        episode.setTitle("Выпуск 1");

        PodcastResponse expected = new PodcastResponse(
                1L, "Подкаст",
                List.of(new PodcastEpisodeResponse(10L, 1, "Выпуск 1", "https://example.com/1.mp3", 600))
        );

        when(podcastRepository.findById(1L)).thenReturn(Optional.of(podcast));
        when(podcastMapper.toEpisodeEntity(epRequest)).thenReturn(episode);
        when(podcastRepository.save(podcast)).thenReturn(podcast);
        when(podcastMapper.toResponse(podcast)).thenReturn(expected);

        // Act
        PodcastResponse actual = podcastService.addEpisode(1L, epRequest);

        // Assert
        assertEquals(1, podcast.getEpisodes().size());
        assertEquals(podcast, episode.getPodcast());
        assertEquals(expected, actual);
    }

    @Test
    void addEpisode_WhenPodcastNotFound_ShouldThrowException() {
        // Arrange
        PodcastEpisodeRequest epRequest = new PodcastEpisodeRequest(1, "Выпуск 1", "https://example.com/1.mp3", 600);
        when(podcastRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> podcastService.addEpisode(99L, epRequest));
    }

    @Test
    void addEpisode_WhenNumberAlreadyExists_ShouldThrowConflict() {
        Podcast podcast = new Podcast();
        podcast.setId(1L);
        PodcastEpisode existing = new PodcastEpisode();
        existing.setEpisodeNumber(1);
        podcast.addEpisode(existing);
        when(podcastRepository.findById(1L)).thenReturn(Optional.of(podcast));

        PodcastEpisodeRequest duplicate = new PodcastEpisodeRequest(1, "Дубль", "https://example.com/d.mp3", 60);

        assertThrows(ConflictException.class, () -> podcastService.addEpisode(1L, duplicate));
        verify(podcastRepository, never()).save(any());
    }

    @Test
    void create_WhenEpisodeNumbersRepeatInRequest_ShouldThrowConflict() {
        PodcastRequest request = new PodcastRequest("Подкаст", List.of(
                new PodcastEpisodeRequest(1, "Первый", "https://example.com/a.mp3", 60),
                new PodcastEpisodeRequest(1, "Дубль", "https://example.com/b.mp3", 60)
        ));

        assertThrows(ConflictException.class, () -> podcastService.create(request));
        verify(podcastRepository, never()).save(any());
    }
}