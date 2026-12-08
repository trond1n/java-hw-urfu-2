package ru.mediaportal.mediaportal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeRequest;
import ru.mediaportal.mediaportal.dto.PodcastRequest;
import ru.mediaportal.mediaportal.dto.PodcastResponse;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
import ru.mediaportal.mediaportal.repository.CommentRepository;
import ru.mediaportal.mediaportal.service.PodcastService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class PodcastIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    @Autowired
    private PodcastService podcastService;

    @Test
    void shouldCreateAndRetrievePodcastWithEpisodesInRealDatabase() {
        PodcastRequest request = new PodcastRequest(
                "Тестовый подкаст",
                List.of(
                        new PodcastEpisodeRequest(1, "Выпуск 1", "https://example.com/1.mp3", 1200),
                        new PodcastEpisodeRequest(2, "Выпуск 2", "https://example.com/2.mp3", 1500)
                )
        );

        PodcastResponse created = podcastService.create(request);
        assertNotNull(created.id());
        assertEquals(2, created.episodes().size());

        PodcastResponse fetched = podcastService.getById(created.id());
        assertEquals("Тестовый подкаст", fetched.title());
        assertEquals(2, fetched.episodes().size());

        podcastService.delete(created.id());
        assertThrows(ResourceNotFoundException.class, () -> podcastService.getById(created.id()));
    }
}