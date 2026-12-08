package ru.mediaportal.mediaportal.dto;

import ru.mediaportal.mediaportal.document.Reply;

import java.time.LocalDateTime;
import java.util.List;

public record CommentResponse(
        String id,
        String contentType,
        Long contentId,
        String author,
        String text,
        LocalDateTime createdAt,
        List<Reply> replies
) {
}