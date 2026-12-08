package ru.mediaportal.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

public record VideoRequest(
        @NotBlank(message = "Заголовок видео не может быть пустым")
        String title,

        @NotBlank(message = "URL видео не может быть пустым")
        @URL(message = "Некорректный формат URL")
        String url,

        @NotNull(message = "Длительность видео обязательна")
        @Positive(message = "Длительность должна быть положительным числом (в секундах)")
        Integer duration
) {
}