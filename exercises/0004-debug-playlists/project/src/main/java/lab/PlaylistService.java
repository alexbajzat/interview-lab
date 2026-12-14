package lab;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlaylistService {
    public record Rename(long id, String title) {}
    public record Summary(long id, String title, int tracks) {}

    private final Playlists playlists;

    public PlaylistService(Playlists playlists) {
        this.playlists = playlists;
    }

    public void renameAll(List<Rename> changes) {
        applyChanges(changes);
    }

    @Transactional
    public void applyChanges(List<Rename> changes) {
        for (Rename change : changes) {
            Playlist playlist = playlists.findById(change.id()).orElseThrow();
            playlist.rename(change.title());
            playlists.save(playlist);
        }
    }

    @Transactional
    public void append(long id, String name) {
        Playlist playlist = playlists.findById(id).orElseThrow();
        playlist.append(name);
    }

    @Transactional(readOnly = true)
    public List<Summary> library() {
        return playlists.findAllByOrderByIdAsc().stream()
                .map(p -> new Summary(p.id(), p.title(), p.trackCount()))
                .toList();
    }
}
