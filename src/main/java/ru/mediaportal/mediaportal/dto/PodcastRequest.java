package ru.mediaportal.mediaportal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PodcastRequest(
        @NotBlank(message = "Заголовок подкаста не может быть пустым")
        String title,

        @NotNull(message = "Список эпизодов не может быть null")
        @Valid
        List<PodcastEpisodeRequest> episodes
) {
}