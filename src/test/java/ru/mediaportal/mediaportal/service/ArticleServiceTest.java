package ru.mediaportal.mediaportal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mediaportal.mediaportal.dto.ArticleRequest;
import ru.mediaportal.mediaportal.dto.ArticleResponse;
import ru.mediaportal.mediaportal.entity.Article;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.mapper.ArticleMapper;
import ru.mediaportal.mediaportal.repository.ArticleRepository;
import ru.mediaportal.mediaportal.repository.CommentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private ArticleMapper articleMapper;

    @InjectMocks
    private ArticleService articleService;

    @Mock
    private CommentRepository commentRepository;

    @Test
    void create_ShouldSaveAndReturnArticleResponse() {
        // Arrange
        LocalDateTime now = LocalDateTime.of(2026, 12, 8, 12, 0);
        ArticleRequest request = new ArticleRequest("Заголовок", "Текст", "Автор", now);
        Article entity = new Article();
        Article savedEntity = new Article();
        savedEntity.setId(1L);
        ArticleResponse expectedResponse = new ArticleResponse(1L, "Заголовок", "Текст", "Автор", now);

        when(articleMapper.toEntity(request)).thenReturn(entity);
        when(articleRepository.save(entity)).thenReturn(savedEntity);
        when(articleMapper.toResponse(savedEntity)).thenReturn(expectedResponse);

        // Act
        ArticleResponse actualResponse = articleService.create(request);

        // Assert
        assertNotNull(actualResponse);
        assertEquals(1L, actualResponse.id());
        assertEquals("Заголовок", actualResponse.title());
        verify(articleRepository).save(entity);
    }

    @Test
    void getById_WhenExists_ShouldReturnArticleResponse() {
        // Arrange
        LocalDateTime now = LocalDateTime.of(2026, 12, 8, 12, 0);
        Article article = new Article();
        article.setId(1L);
        ArticleResponse expectedResponse = new ArticleResponse(1L, "Заголовок", "Текст", "Автор", now);

        when(articleRepository.findById(1L)).thenReturn(Optional.of(article));
        when(articleMapper.toResponse(article)).thenReturn(expectedResponse);

        // Act
        ArticleResponse result = articleService.getById(1L);

        // Assert
        assertEquals(expectedResponse, result);
    }

    @Test
    void getById_WhenNotFound_ShouldThrowResourceNotFoundException() {
        // Arrange
        when(articleRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> articleService.getById(99L));
    }

    @Test
    void getAll_ShouldReturnListOfArticles() {
        // Arrange
        Article article = new Article();
        ArticleResponse response = new ArticleResponse(1L, "Заголовок", "Текст", "Автор", LocalDateTime.now());
        when(articleRepository.findAll()).thenReturn(List.of(article));
        when(articleMapper.toResponse(article)).thenReturn(response);

        // Act
        List<ArticleResponse> result = articleService.getAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals(response, result.get(0));
    }

    @Test
    void delete_WhenNotExists_ShouldThrowResourceNotFoundException() {
        // Arrange
        when(articleRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> articleService.delete(99L));
        verify(articleRepository, never()).deleteById(any());
    }

    @Test
    void delete_WhenExists_ShouldDeleteArticleAndItsComments() {
        when(articleRepository.existsById(1L)).thenReturn(true);

        articleService.delete(1L);

        verify(articleRepository).deleteById(1L);
        verify(commentRepository).deleteByContentTypeAndContentId("ARTICLE", 1L);
    }
}