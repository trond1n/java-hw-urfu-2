package ru.mediaportal.mediaportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mediaportal.mediaportal.dto.CommentRequest;
import ru.mediaportal.mediaportal.dto.CommentResponse;
import ru.mediaportal.mediaportal.dto.ReplyRequest;
import ru.mediaportal.mediaportal.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(@Valid @RequestBody CommentRequest request) {
        return commentService.create(request);
    }

    @GetMapping
    public List<CommentResponse> getByContent(
            @RequestParam String contentType,
            @RequestParam Long contentId
    ) {
        return commentService.getByContent(contentType, contentId);
    }

    @PostMapping("/{commentId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addReply(
            @PathVariable String commentId,
            @RequestParam(required = false) String parentReplyId,
            @Valid @RequestBody ReplyRequest request
    ) {
        return commentService.addReply(commentId, parentReplyId, request);
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String commentId) {
        commentService.delete(commentId);
    }
}