package ru.mediaportal.mediaportal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class MediaPortalIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullEndToEndCrudAndCommentsFlow() throws Exception {
        // 1. Создание статьи -> 201 Created
        String createArticleJson = """
                {
                  "title": "Интеграционная статья",
                  "content": "Полный цикл проверки через MockMvc",
                  "author": "Тестер",
                  "publishedAt": "2026-12-08T12:00:00"
                }
                """;
        MvcResult createResult = mockMvc.perform(post("/api/v1/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createArticleJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        JsonNode createdArticle = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long articleId = createdArticle.get("id").asLong();

        // 2. Получение статьи -> 200 OK
        mockMvc.perform(get("/api/v1/articles/" + articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Интеграционная статья"));

        // 3. Ошибка валидации -> 400 Bad Request
        mockMvc.perform(post("/api/v1/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // 4. Несуществующий ресурс -> 404 Not Found
        mockMvc.perform(get("/api/v1/articles/999999"))
                .andExpect(status().isNotFound());

        // 5. Создание комментария в MongoDB с metadata -> 201 Created
        String commentJson = """
                {
                  "contentType": "ARTICLE",
                  "contentId": %d,
                  "author": "Читатель",
                  "text": "Комментарий первого уровня",
                  "metadata": {"source": "web", "rating": 5}
                }
                """.formatted(articleId);

        MvcResult commentResult = mockMvc.perform(post("/api/v1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(commentJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.metadata.rating").value(5))
                .andReturn();

        String commentId = objectMapper.readTree(commentResult.getResponse().getContentAsString()).get("id").asText();

        // 6. Добавление ответа 1-го уровня -> получаем его replyId
        MvcResult reply1Result = mockMvc.perform(post("/api/v1/comments/" + commentId + "/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\": \"Автор\", \"text\": \"Ответ 1 уровня\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String reply1Id = objectMapper.readTree(reply1Result.getResponse().getContentAsString())
                .get("replies").get(0).get("id").asText();

        // 7. Добавление вложенного ответа 2-го уровня по parentReplyId
        mockMvc.perform(post("/api/v1/comments/" + commentId + "/replies")
                        .param("parentReplyId", reply1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\": \"Читатель\", \"text\": \"Ответ 2 уровня\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.replies[0].replies[0].text").value("Ответ 2 уровня"));

        // 8. Удаление статьи -> 204 No Content (и каскадное удаление комментариев из MongoDB)
        mockMvc.perform(delete("/api/v1/articles/" + articleId))
                .andExpect(status().isNoContent());
    }
}