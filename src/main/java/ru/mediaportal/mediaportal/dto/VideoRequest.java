package ru.mediaportal.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record VideoRequest(
        @NotBlank(message = "Заголовок видео не может быть пустым")
        @Size(max = 255, message = "Максимальная длина поля — {max} символов")
        String title,

        @NotBlank(message = "URL видео не может быть пустым")
        @URL(message = "Некорректный формат URL")
        @Size(max = 500, message = "Максимальная длина поля — {max} символов")
        String url,

        @NotNull(message = "Длительность видео обязательна")
        @Positive(message = "Длительность должна быть положительным числом (в секундах)")
        Integer duration
) {
}