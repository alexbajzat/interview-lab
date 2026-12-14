package lab;

import jakarta.persistence.*;

@Entity
public class Track {
    @Id @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlist playlist;

    protected Track() {}

    Track(String name) {
        this.name = name;
    }
}
