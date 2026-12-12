package ru.mediaportal.mediaportal.mapper;

import org.springframework.stereotype.Component;
import ru.mediaportal.mediaportal.document.Comment;
import ru.mediaportal.mediaportal.document.Reply;
import ru.mediaportal.mediaportal.dto.CommentRequest;
import ru.mediaportal.mediaportal.dto.CommentResponse;
import ru.mediaportal.mediaportal.dto.ReplyRequest;
import ru.mediaportal.mediaportal.dto.ReplyResponse;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class CommentMapper {

    public Comment toDocument(CommentRequest request) {
        Comment comment = new Comment();
        comment.setContentType(request.contentType());
        comment.setContentId(request.contentId());
        comment.setAuthor(request.author());
        comment.setText(request.text());
        comment.setCreatedAt(LocalDateTime.now());
        if (request.metadata() != null) {
            comment.setMetadata(request.metadata());
        }
        return comment;
    }

    public Reply toReply(ReplyRequest request) {
        return new Reply(request.author(), request.text(), LocalDateTime.now());
    }

    public CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContentType(),
                comment.getContentId(),
                comment.getAuthor(),
                comment.getText(),
                comment.getCreatedAt(),
                comment.getMetadata(),
                mapReplies(comment.getReplies())
        );
    }

    private List<ReplyResponse> mapReplies(List<Reply> replies) {
        if (replies == null) {
            return List.of();
        }
        return replies.stream()
                .map(r -> new ReplyResponse(r.getId(), r.getAuthor(), r.getText(), r.getCreatedAt(), mapReplies(r.getReplies())))
                .toList();
    }
}