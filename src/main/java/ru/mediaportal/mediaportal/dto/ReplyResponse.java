package ru.mediaportal.mediaportal.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReplyResponse(
        String id,
        String author,
        String text,
        LocalDateTime createdAt,
        List<ReplyResponse> replies
) {
}