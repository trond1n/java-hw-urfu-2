package ru.mediaportal.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.Map;

public record CommentRequest(
        @NotBlank(message = "Тип контента обязателен")
        @Pattern(regexp = "ARTICLE|VIDEO|PODCAST", message = "Допустимые типы контента: ARTICLE, VIDEO, PODCAST")
        String contentType,

        @NotNull(message = "ID контента обязателен")
        Long contentId,

        @NotBlank(message = "Имя автора не может быть пустым")
        String author,

        @NotBlank(message = "Текст комментария не может быть пустым")
        String text,

        Map<String, Object> metadata
) {
}