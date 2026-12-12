package ru.mediaportal.mediaportal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mediaportal.mediaportal.document.Comment;
import ru.mediaportal.mediaportal.document.Reply;
import ru.mediaportal.mediaportal.dto.CommentRequest;
import ru.mediaportal.mediaportal.dto.CommentResponse;
import ru.mediaportal.mediaportal.dto.ReplyRequest;
import ru.mediaportal.mediaportal.dto.ReplyResponse;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.mapper.CommentMapper;
import ru.mediaportal.mediaportal.repository.ArticleRepository;
import ru.mediaportal.mediaportal.repository.CommentRepository;
import ru.mediaportal.mediaportal.repository.PodcastRepository;
import ru.mediaportal.mediaportal.repository.VideoRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private VideoRepository videoRepository;

    @Mock
    private PodcastRepository podcastRepository;

    @Spy
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentService commentService;

    @Test
    void create_WhenContentNotExists_ShouldThrowNotFound() {
        when(articleRepository.existsById(99L)).thenReturn(false);
        CommentRequest request = new CommentRequest("ARTICLE", 99L, "Автор", "Текст", null);

        assertThrows(ResourceNotFoundException.class, () -> commentService.create(request));
        verify(commentRepository, never()).save(any());
    }

    @Test
    void create_WhenContentExists_ShouldSaveCommentWithMetadata() {
        when(videoRepository.existsById(1L)).thenReturn(true);
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Map<String, Object> metadata = Map.of("source", "mobile", "rating", 5);

        CommentResponse response = commentService.create(new CommentRequest("VIDEO", 1L, "Автор", "Текст", metadata));

        verify(commentRepository).save(argThat(comment -> metadata.equals(comment.getMetadata())));
        assertEquals(metadata, response.metadata());
        assertTrue(response.replies().isEmpty());
    }

    @Test
    void getByContent_WhenUnknownType_ShouldThrowIllegalArgument() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> commentService.getByContent("FOO", 1L));
        assertEquals("Неизвестный тип контента: FOO", error.getMessage());
    }

    @Test
    void addReply_WhenCommentNotFound_ShouldThrowNotFound() {
        when(commentRepository.findById("missing")).thenReturn(Optional.empty());
        ReplyRequest request = new ReplyRequest("Автор", "Ответ");

        assertThrows(ResourceNotFoundException.class, () -> commentService.addReply("missing", null, request));
        verify(commentRepository, never()).save(any());
    }

    @Test
    void addReply_WithoutParent_ShouldAddFirstLevelReply() {
        Comment comment = new Comment();
        when(commentRepository.findById("c1")).thenReturn(Optional.of(comment));
        when(commentRepository.save(comment)).thenReturn(comment);

        CommentResponse response = commentService.addReply("c1", null, new ReplyRequest("Автор", "Ответ"));

        ReplyResponse added = response.replies().getFirst();
        assertEquals("Ответ", added.text());
        assertFalse(added.id().isBlank());
        verify(commentRepository).save(comment);
    }

    @Test
    void addReply_WithParentOnSecondLevel_ShouldFindParentRecursively() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 1, 12, 0);
        Reply secondLevel = new Reply("r2", "Автор", "Ответ 2", createdAt, new ArrayList<>());
        Reply firstLevel = new Reply("r1", "Автор", "Ответ 1", createdAt, List.of(secondLevel));
        Comment comment = new Comment();
        comment.getReplies().add(firstLevel);
        when(commentRepository.findById("c1")).thenReturn(Optional.of(comment));
        when(commentRepository.save(comment)).thenReturn(comment);

        CommentResponse response = commentService.addReply(
                "c1", "r2", new ReplyRequest("Читатель", "Ответ 3"));

        List<ReplyResponse> nested = response.replies().getFirst().replies().getFirst().replies();
        assertEquals(List.of("Ответ 3"), nested.stream().map(ReplyResponse::text).toList());
        verify(commentRepository).save(comment);
    }

    @Test
    void addReply_WhenParentReplyNotFound_ShouldThrowNotFound() {
        Comment comment = new Comment();
        when(commentRepository.findById("c1")).thenReturn(Optional.of(comment));
        ReplyRequest request = new ReplyRequest("Автор", "Ответ");

        assertThrows(ResourceNotFoundException.class, () -> commentService.addReply("c1", "missing", request));
        verify(commentRepository, never()).save(any());
    }
}
