package ru.mediaportal.mediaportal;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeRequest;
import ru.mediaportal.mediaportal.dto.PodcastEpisodeResponse;
import ru.mediaportal.mediaportal.dto.PodcastRequest;
import ru.mediaportal.mediaportal.dto.PodcastResponse;
import ru.mediaportal.mediaportal.exception.ConflictException;
import ru.mediaportal.mediaportal.exception.ResourceNotFoundException;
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

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void getAll_ShouldLoadPodcastsAndEpisodesInOneQuery() {
        PodcastEpisodeRequest episode = new PodcastEpisodeRequest(1, "Выпуск", "https://example.com/1.mp3", 60);
        PodcastResponse first = podcastService.create(new PodcastRequest("Первый", List.of(episode)));
        PodcastResponse second = podcastService.create(new PodcastRequest("Второй", List.of(episode)));
        PodcastResponse empty = podcastService.create(new PodcastRequest("Без выпусков", List.of()));

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        boolean previouslyEnabled = stats.isStatisticsEnabled();
        stats.setStatisticsEnabled(true);
        try {
            long before = stats.getPrepareStatementCount();
            List<PodcastResponse> podcasts = podcastService.getAll();
            assertEquals(1L, stats.getPrepareStatementCount() - before);
            assertTrue(podcasts.containsAll(List.of(first, second, empty)));
        } finally {
            stats.setStatisticsEnabled(previouslyEnabled);
        }
    }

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

    @Test
    void update_WhenNewEpisodesReuseOldNumbers_ShouldReplaceEpisodes() {
        PodcastResponse created = podcastService.create(new PodcastRequest("Подкаст", List.of(
                new PodcastEpisodeRequest(1, "Старый 1", "https://example.com/old1.mp3", 100),
                new PodcastEpisodeRequest(2, "Старый 2", "https://example.com/old2.mp3", 200)
        )));

        PodcastResponse updated = podcastService.update(created.id(), new PodcastRequest("Подкаст v2", List.of(
                new PodcastEpisodeRequest(1, "Новый 1", "https://example.com/new1.mp3", 300)
        )));

        PodcastResponse fetched = podcastService.getById(created.id());
        assertEquals("Подкаст v2", fetched.title());
        assertEquals(List.of("Новый 1"), fetched.episodes().stream().map(PodcastEpisodeResponse::title).toList());
        assertEquals(updated, fetched);
    }

    @Test
    void addEpisode_WhenEpisodeNumberAlreadyExists_ShouldLeavePodcastUnchanged() {
        PodcastResponse created = podcastService.create(new PodcastRequest("Подкаст", List.of(
                new PodcastEpisodeRequest(1, "Выпуск 1", "https://example.com/1.mp3", 100)
        )));
        PodcastEpisodeRequest duplicate = new PodcastEpisodeRequest(1, "Дубль", "https://example.com/d.mp3", 100);

        assertThrows(ConflictException.class, () -> podcastService.addEpisode(created.id(), duplicate));
        assertEquals(created, podcastService.getById(created.id()));
    }

    @Test
    void createAndGetById_ShouldReturnEpisodesSortedByNumber() {
        PodcastResponse created = podcastService.create(new PodcastRequest("Подкаст", List.of(
                new PodcastEpisodeRequest(2, "Второй", "https://example.com/2.mp3", 100),
                new PodcastEpisodeRequest(1, "Первый", "https://example.com/1.mp3", 100)
        )));

        assertEquals(List.of(1, 2),
                created.episodes().stream().map(PodcastEpisodeResponse::episodeNumber).toList());
        assertEquals(created, podcastService.getById(created.id()));
    }
}
