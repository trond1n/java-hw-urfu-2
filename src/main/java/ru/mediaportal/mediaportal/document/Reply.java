package ru.mediaportal.mediaportal.document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reply {
    private String id = UUID.randomUUID().toString();
    private String author;
    private String text;
    private LocalDateTime createdAt;
    private List<Reply> replies = new ArrayList<>();

    public Reply(String author, String text, LocalDateTime createdAt) {
        this.id = UUID.randomUUID().toString();
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }
}