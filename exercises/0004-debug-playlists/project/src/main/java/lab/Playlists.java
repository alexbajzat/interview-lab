package lab;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Playlists extends JpaRepository<Playlist, Long> {
    List<Playlist> findAllByOrderByIdAsc();
}
