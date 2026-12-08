package ru.mediaportal.mediaportal.mapper;

import org.springframework.stereotype.Component;
import ru.mediaportal.mediaportal.dto.ArticleRequest;
import ru.mediaportal.mediaportal.dto.ArticleResponse;
import ru.mediaportal.mediaportal.entity.Article;

@Component
public class ArticleMapper {

    public Article toEntity(ArticleRequest request) {
        Article article = new Article();
        article.setTitle(request.title());
        article.setContent(request.content());
        article.setAuthor(request.author());
        article.setPublishedAt(request.publishedAt());
        return article;
    }

    public ArticleResponse toResponse(Article article) {
        return new ArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getAuthor(),
                article.getPublishedAt()
        );
    }
}