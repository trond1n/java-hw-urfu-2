package ru.mediaportal.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.mediaportal.entity.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {
}