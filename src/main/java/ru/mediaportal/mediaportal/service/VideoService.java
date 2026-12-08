package ru.mediaportal.mediaportal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.mediaportal.dto.VideoRequest;
import ru.mediaportal.mediaportal.dto.VideoResponse;
import ru.mediaportal.mediaportal.entity.Video;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.mapper.VideoMapper;
import ru.mediaportal.mediaportal.repository.CommentRepository;
import ru.mediaportal.mediaportal.repository.VideoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;
    private final CommentRepository commentRepository;
    private final VideoMapper videoMapper;

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video video = videoMapper.toEntity(request);
        Video savedVideo = videoRepository.save(video);
        return videoMapper.toResponse(savedVideo);
    }

    @Transactional(readOnly = true)
    public VideoResponse getById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Видео с id " + id + " не найдено"));
        return videoMapper.toResponse(video);
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> getAll() {
        return videoRepository.findAll().stream()
                .map(videoMapper::toResponse)
                .toList();
    }

    @Transactional
    public VideoResponse update(Long id, VideoRequest request) {
        Video existingVideo = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Видео с id " + id + " не найдено"));

        existingVideo.setTitle(request.title());
        existingVideo.setUrl(request.url());
        existingVideo.setDuration(request.duration());

        Video updatedVideo = videoRepository.save(existingVideo);
        return videoMapper.toResponse(updatedVideo);
    }

    @Transactional
    public void delete(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Видео с id " + id + " не найдено");
        }
        videoRepository.deleteById(id);
        commentRepository.deleteByContentTypeAndContentId("VIDEO", id);
    }
}