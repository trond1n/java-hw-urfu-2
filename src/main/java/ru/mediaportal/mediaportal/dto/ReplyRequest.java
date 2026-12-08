package ru.mediaportal.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;

public record ReplyRequest(
        @NotBlank(message = "Имя автора ответа не может быть пустым")
        String author,

        @NotBlank(message = "Текст ответа не может быть пустым")
        String text
) {
}