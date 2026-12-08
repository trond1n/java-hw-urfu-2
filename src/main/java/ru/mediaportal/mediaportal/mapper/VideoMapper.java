package ru.mediaportal.mediaportal.mapper;

import org.springframework.stereotype.Component;
import ru.mediaportal.mediaportal.dto.VideoRequest;
import ru.mediaportal.mediaportal.dto.VideoResponse;
import ru.mediaportal.mediaportal.entity.Video;

@Component
public class VideoMapper {

    public Video toEntity(VideoRequest request) {
        Video video = new Video();
        video.setTitle(request.title());
        video.setUrl(request.url());
        video.setDuration(request.duration());
        return video;
    }

    public VideoResponse toResponse(Video video) {
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getUrl(),
                video.getDuration()
        );
    }
}