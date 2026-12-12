package ru.mediaportal.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ArticleRequest(
        @NotBlank(message = "Заголовок статьи не может быть пустым")
        @Size(max = 255, message = "Максимальная длина поля — {max} символов")
        String title,

        @NotBlank(message = "Текст статьи не может быть пустым")
        String content,

        @NotBlank(message = "Автор статьи не может быть пустым")
        @Size(max = 255, message = "Максимальная длина поля — {max} символов")
        String author,

        @NotNull(message = "Дата публикации обязательна")
        LocalDateTime publishedAt
) {
}