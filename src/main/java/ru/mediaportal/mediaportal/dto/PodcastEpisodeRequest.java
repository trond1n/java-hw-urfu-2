package ru.mediaportal.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

public record PodcastEpisodeRequest(
        @NotNull(message = "Номер эпизода обязателен")
        @Positive(message = "Номер эпизода должен быть положительным")
        Integer episodeNumber,

        @NotBlank(message = "Заголовок эпизода не может быть пустым")
        String title,

        @NotBlank(message = "URL аудиофайла не может быть пустым")
        @URL(message = "Некорректный формат URL аудиофайла")
        String audioUrl,

        @NotNull(message = "Длительность эпизода обязательна")
        @Positive(message = "Длительность должна быть положительным числом (в секундах)")
        Integer duration
) {
}