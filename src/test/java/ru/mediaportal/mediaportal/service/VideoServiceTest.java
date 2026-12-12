package ru.mediaportal.mediaportal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mediaportal.mediaportal.dto.VideoRequest;
import ru.mediaportal.mediaportal.dto.VideoResponse;
import ru.mediaportal.mediaportal.entity.Video;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.mapper.VideoMapper;
import ru.mediaportal.mediaportal.repository.CommentRepository;
import ru.mediaportal.mediaportal.repository.VideoRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository videoRepository;

    @Mock
    private VideoMapper videoMapper;

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private VideoService videoService;

    @Test
    void create_ShouldSaveAndReturnVideoResponse() {
        // Arrange
        VideoRequest request = new VideoRequest("Видео", "https://example.com/v.mp4", 120);
        Video entity = new Video();
        Video savedEntity = new Video();
        savedEntity.setId(1L);
        VideoResponse expected = new VideoResponse(1L, "Видео", "https://example.com/v.mp4", 120);

        when(videoMapper.toEntity(request)).thenReturn(entity);
        when(videoRepository.save(entity)).thenReturn(savedEntity);
        when(videoMapper.toResponse(savedEntity)).thenReturn(expected);

        // Act
        VideoResponse actual = videoService.create(request);

        // Assert
        assertEquals(expected, actual);
        verify(videoRepository).save(entity);
    }

    @Test
    void update_WhenExists_ShouldUpdateAndReturnResponse() {
        // Arrange
        VideoRequest request = new VideoRequest("Новое видео", "https://example.com/v2.mp4", 300);
        Video existing = new Video();
        existing.setId(1L);
        VideoResponse expected = new VideoResponse(1L, "Новое видео", "https://example.com/v2.mp4", 300);

        when(videoRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(videoRepository.save(existing)).thenReturn(existing);
        when(videoMapper.toResponse(existing)).thenReturn(expected);

        // Act
        VideoResponse actual = videoService.update(1L, request);

        // Assert
        assertEquals("Новое видео", existing.getTitle());
        assertEquals(300, existing.getDuration());
        assertEquals(expected, actual);
    }

    @Test
    void getById_WhenNotFound_ShouldThrowException() {
        // Arrange
        when(videoRepository.findById(404L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> videoService.getById(404L));
    }

    @Test
    void delete_WhenExists_ShouldDeleteVideoAndItsComments() {
        // Arrange
        when(videoRepository.existsById(1L)).thenReturn(true);

        // Act
        videoService.delete(1L);

        // Assert
        verify(videoRepository).deleteById(1L);
        verify(commentRepository).deleteByContentTypeAndContentId("VIDEO", 1L);
    }
}