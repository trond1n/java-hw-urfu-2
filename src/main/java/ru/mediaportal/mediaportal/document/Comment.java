package ru.mediaportal.mediaportal.document;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "comments")
@CompoundIndex(name = "content_idx", def = "{'contentType': 1, 'contentId': 1}")
@Getter
@Setter
@NoArgsConstructor
public class Comment {

    @Id
    private String id;

    private String contentType;
    private Long contentId;
    private String author;
    private String text;
    private LocalDateTime createdAt;
    private Map<String, Object> metadata = new HashMap<>();
    private List<Reply> replies = new ArrayList<>();
}