package ru.mediaportal.mediaportal.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "podcasts")
@Getter
@Setter
@NoArgsConstructor
public class Podcast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @OrderBy("episodeNumber ASC")
    @OneToMany(mappedBy = "podcast", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PodcastEpisode> episodes = new ArrayList<>();

    public void addEpisode(PodcastEpisode episode) {
        episodes.add(episode);
        episode.setPodcast(this);
    }

    public void clearEpisodes() {
        for (PodcastEpisode episode : episodes) {
            episode.setPodcast(null);
        }
        episodes.clear();
    }
}