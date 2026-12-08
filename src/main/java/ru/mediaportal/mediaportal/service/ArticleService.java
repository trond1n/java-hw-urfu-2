package ru.mediaportal.mediaportal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.mediaportal.dto.ArticleRequest;
import ru.mediaportal.mediaportal.dto.ArticleResponse;
import ru.mediaportal.mediaportal.entity.Article;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.mapper.ArticleMapper;
import ru.mediaportal.mediaportal.repository.ArticleRepository;
import ru.mediaportal.mediaportal.repository.CommentRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final ArticleMapper articleMapper;

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article article = articleMapper.toEntity(request);
        Article savedArticle = articleRepository.save(article);
        return articleMapper.toResponse(savedArticle);
    }

    @Transactional(readOnly = true)
    public ArticleResponse getById(Long id) {
        Article article = articleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Статья с id " + id + " не найдена"));
        return articleMapper.toResponse(article);
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> getAll() {
        return articleRepository.findAll().stream().map(articleMapper::toResponse).toList();
    }

    @Transactional
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article existingArticle = articleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Статья с id " + id + " не найдена"));

        existingArticle.setTitle(request.title());
        existingArticle.setContent(request.content());
        existingArticle.setAuthor(request.author());
        existingArticle.setPublishedAt(request.publishedAt());

        Article updatedArticle = articleRepository.save(existingArticle);
        return articleMapper.toResponse(updatedArticle);
    }

    @Transactional
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Статья с id " + id + " не найдена");
        }
        articleRepository.deleteById(id);
        commentRepository.deleteByContentTypeAndContentId("ARTICLE", id);
    }

}