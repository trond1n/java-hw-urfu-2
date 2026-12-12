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
import ru.mediaportal.mediaportal.repository.CommentRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertTrue;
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

    @Autowired
    private CommentRepository commentRepository;

    @Test
    void videoCrud_ShouldPersistChangesAndReturn404AfterDeletion() throws Exception {
        String videos = "/api/v1/videos";
        String initial = """
                {"title":"%s","url":"%s","duration":60}
                """.formatted("v".repeat(255), "https://example.com/" + "a".repeat(480));
        MvcResult created = mockMvc.perform(post(videos).contentType(MediaType.APPLICATION_JSON).content(initial))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsByteArray()).get("id").asLong();
        String video = videos + "/" + id;

        mockMvc.perform(get(video))
                .andExpect(status().isOk())
                .andExpect(content().json(initial));
        mockMvc.perform(get(videos))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isNotEmpty());

        String updated = """
                {"title":"Updated","url":"https://example.com/new.mp4","duration":90}
                """;
        mockMvc.perform(put(video).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(content().json(updated));
        mockMvc.perform(get(video))
                .andExpect(status().isOk())
                .andExpect(content().json(updated));
        mockMvc.perform(delete(video)).andExpect(status().isNoContent());
        mockMvc.perform(get(video))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void oversizedFields_ShouldReturn400WithFieldErrors() throws Exception {
        String longName = "x".repeat(256);
        String longUrl = "https://example.com/" + "a".repeat(481);
        mockMvc.perform(post("/api/v1/articles").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"%s","author":"%s","content":"Text","publishedAt":"2026-01-01T12:00:00"}
                """.formatted(longName, longName)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.author").exists());
        mockMvc.perform(post("/api/v1/videos").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"%s","url":"%s","duration":60}
                """.formatted(longName, longUrl)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.url").exists());
        mockMvc.perform(post("/api/v1/podcasts").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"%s","episodes":[{"episodeNumber":1,"title":"%s","audioUrl":"%s","duration":60}]}
                """.formatted(longName, longName, longUrl)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors['episodes[0].title']").exists())
                .andExpect(jsonPath("$.validationErrors['episodes[0].audioUrl']").exists());
    }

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

        String commentId = objectMapper.readTree(commentResult.getResponse().getContentAsString()).get("id").asString();

        // 6. Добавление ответа 1-го уровня -> получаем его replyId
        MvcResult reply1Result = mockMvc.perform(post("/api/v1/comments/" + commentId + "/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\": \"Автор\", \"text\": \"Ответ 1 уровня\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String reply1Id = objectMapper.readTree(reply1Result.getResponse().getContentAsString())
                .get("replies").get(0).get("id").asString();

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

        assertTrue(commentRepository.findByContentTypeAndContentIdOrderByCreatedAtDesc("ARTICLE", articleId).isEmpty());
    }

    @Test
    void podcastEpisodes_ShouldReturnCorrectStatuses() throws Exception {
        String createJson = """
                {
                  "title": "HTTP-подкаст",
                  "episodes": [
                    {"episodeNumber": 2, "title": "Второй", "audioUrl": "https://example.com/2.mp3", "duration": 200},
                    {"episodeNumber": 1, "title": "Первый", "audioUrl": "https://example.com/1.mp3", "duration": 100}
                  ]
                }
                """;
        MvcResult created = mockMvc.perform(post("/api/v1/podcasts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.episodes[0].episodeNumber").value(1))
                .andExpect(jsonPath("$.episodes[1].episodeNumber").value(2))
                .andReturn();
        long podcastId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();
        String podcastUrl = "/api/v1/podcasts/" + podcastId;

        String episodeJson = """
                {"episodeNumber": 1, "title": "Новый первый", "audioUrl": "https://example.com/n.mp3", "duration": 300}
                """.strip();
        mockMvc.perform(put(podcastUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"HTTP-подкаст v2\",\"episodes\":[" + episodeJson + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes.length()").value(1))
                .andExpect(jsonPath("$.episodes[0].title").value("Новый первый"));

        mockMvc.perform(post(podcastUrl + "/episodes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(episodeJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(put(podcastUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Не должно сохраниться\",\"episodes\":[" + episodeJson + "," + episodeJson + "]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Номер эпизода 1 повторяется в запросе"));

        mockMvc.perform(get(podcastUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("HTTP-подкаст v2"))
                .andExpect(jsonPath("$.episodes.length()").value(1));
    }

    @Test
    void badRequests_ShouldReturn400WithClearMessage() throws Exception {
        mockMvc.perform(get("/api/v1/comments"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Отсутствует обязательный параметр запроса: contentType"));

        mockMvc.perform(get("/api/v1/comments").param("contentType", "FOO").param("contentId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Неизвестный тип контента: FOO"));

        mockMvc.perform(get("/api/v1/videos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректное значение параметра 'id': abc"));

        mockMvc.perform(post("/api/v1/podcasts").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Тело запроса не является корректным JSON или содержит значение неверного типа"));

        mockMvc.perform(post("/api/v1/podcasts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Подкаст\",\"episodes\":[null]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors['episodes[0]']").value("Эпизод не может быть null"));

        mockMvc.perform(get("/api/v1/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Эндпоинт /api/v1/nope не существует"));
    }
}