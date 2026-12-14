package lab;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Playlist {
    @Id @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String title;

    @OneToMany(mappedBy = "playlist", cascade = CascadeType.PERSIST)
    private List<Track> tracks = new ArrayList<>();

    protected Playlist() {}

    public Long id() { return id; }
    public String title() { return title; }
    public int trackCount() { return tracks.size(); }

    public void rename(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("A playlist needs a title");
        }
        this.title = title.strip();
    }

    public void append(String name) {
        tracks.add(new Track(name));
    }
}
