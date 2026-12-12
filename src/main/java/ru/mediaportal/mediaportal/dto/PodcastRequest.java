package ru.mediaportal.mediaportal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PodcastRequest(
        @NotBlank(message = "Заголовок подкаста не может быть пустым")
        @Size(max = 255, message = "Максимальная длина поля — {max} символов")
        String title,

        List<@NotNull(message = "Эпизод не может быть null") @Valid PodcastEpisodeRequest> episodes
) {
}