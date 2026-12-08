package ru.mediaportal.mediaportal.document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reply {
    private String author;
    private String text;
    private LocalDateTime createdAt;
}