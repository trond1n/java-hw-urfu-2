package ru.mediaportal.mediaportal.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record CommentResponse(
        String id,
        String contentType,
        Long contentId,
        String author,
        String text,
        LocalDateTime createdAt,
        Map<String, Object> metadata,
        List<ReplyResponse> replies
) {
}