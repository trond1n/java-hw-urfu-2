package ru.mediaportal.mediaportal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mediaportal.mediaportal.document.Comment;
import ru.mediaportal.mediaportal.document.Reply;
import ru.mediaportal.mediaportal.dto.CommentRequest;
import ru.mediaportal.mediaportal.dto.CommentResponse;
import ru.mediaportal.mediaportal.dto.ReplyRequest;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.repository.ArticleRepository;
import ru.mediaportal.mediaportal.repository.CommentRepository;
import ru.mediaportal.mediaportal.repository.PodcastRepository;
import ru.mediaportal.mediaportal.repository.VideoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final VideoRepository videoRepository;
    private final PodcastRepository podcastRepository;

    public CommentResponse create(CommentRequest request) {
        validateContentExists(request.contentType(), request.contentId());

        Comment comment = new Comment();
        comment.setContentType(request.contentType());
        comment.setContentId(request.contentId());
        comment.setAuthor(request.author());
        comment.setText(request.text());
        comment.setCreatedAt(LocalDateTime.now());

        return toResponse(commentRepository.save(comment));
    }

    public List<CommentResponse> getByContent(String contentType, Long contentId) {
        String normalizedType = contentType.toUpperCase();
        validateContentExists(normalizedType, contentId);

        return commentRepository.findByContentTypeAndContentIdOrderByCreatedAtDesc(normalizedType, contentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CommentResponse addReply(String commentId, ReplyRequest request) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Комментарий с id " + commentId + " не найден"));

        Reply reply = new Reply(request.author(), request.text(), LocalDateTime.now());
        comment.getReplies().add(reply);

        return toResponse(commentRepository.save(comment));
    }

    public void delete(String commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw new ResourceNotFoundException("Комментарий с id " + commentId + " не найден");
        }
        commentRepository.deleteById(commentId);
    }

    private void validateContentExists(String contentType, Long contentId) {
        boolean exists = switch (contentType) {
            case "ARTICLE" -> articleRepository.existsById(contentId);
            case "VIDEO" -> videoRepository.existsById(contentId);
            case "PODCAST" -> podcastRepository.existsById(contentId);
            default -> throw new IllegalArgumentException("Неизвестный тип контента: " + contentType);
        };
        if (!exists) {
            throw new ResourceNotFoundException(contentType + " с id " + contentId + " не найден");
        }
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContentType(),
                comment.getContentId(),
                comment.getAuthor(),
                comment.getText(),
                comment.getCreatedAt(),
                comment.getReplies()
        );
    }
}