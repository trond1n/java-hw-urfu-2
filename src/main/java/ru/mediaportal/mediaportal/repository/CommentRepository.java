package ru.mediaportal.mediaportal.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ru.mediaportal.mediaportal.document.Comment;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, String> {

    List<Comment> findByContentTypeAndContentIdOrderByCreatedAtDesc(String contentType, Long contentId);

    void deleteByContentTypeAndContentId(String contentType, Long contentId);
}