package ru.mediaportal.mediaportal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.mediaportal.mediaportal.dto.ArticleRequest;
import ru.mediaportal.mediaportal.dto.ArticleResponse;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.service.ArticleService;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ArticleController.class)
class ArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArticleService articleService;

    @Test
    void create_WhenValidRequest_ShouldReturn201AndJson() throws Exception {
        LocalDateTime publishedAt = LocalDateTime.of(2026, 12, 8, 12, 0);
        ArticleResponse response = new ArticleResponse(1L, "Заголовок", "Контент", "Автор", publishedAt);

        when(articleService.create(any(ArticleRequest.class))).thenReturn(response);

        String requestJson = """
                {
                  "title": "Заголовок",
                  "content": "Контент",
                  "author": "Автор",
                  "publishedAt": "2026-12-08T12:00:00"
                }
                """;

        mockMvc.perform(post("/api/v1/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Заголовок"));
    }

    @Test
    void create_WhenInvalidRequest_ShouldReturn400WithValidationErrors() throws Exception {
        String invalidJson = """
                {
                  "title": "",
                  "content": "",
                  "author": ""
                }
                """;

        mockMvc.perform(post("/api/v1/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void getById_WhenNotFound_ShouldReturn404() throws Exception {
        when(articleService.getById(999L))
                .thenThrow(new ResourceNotFoundException("Статья с id 999 не найдена"));

        mockMvc.perform(get("/api/v1/articles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Статья с id 999 не найдена"));
    }
}