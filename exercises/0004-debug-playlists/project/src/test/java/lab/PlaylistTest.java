package lab;

import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import lab.PlaylistService.Rename;
import lab.PlaylistService.Summary;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(classes = PlaylistTest.App.class)
class PlaylistTest {
    @SpringBootApplication
    static class App {}

    @Autowired PlaylistService service;
    @Autowired JdbcTemplate db;
    @Autowired EntityManagerFactory emf;

    @BeforeEach
    void seed() {
        db.update("delete from track");
        db.update("delete from playlist");
        db.update("insert into playlist (id, title) values (10, 'Commute'), (20, 'Focus'), (30, 'Run')");
        db.update("""
                insert into track (id, name, playlist_id)
                values (101, 'Rain', 10), (102, 'Fog', 10), (103, 'Sun', 30)
                """);
    }

    private List<String> titles() {
        return db.queryForList("select title from playlist order by id", String.class);
    }

    @Test
    void validBatch() {
        service.renameAll(List.of(new Rename(10, " Bus "), new Rename(30, "Walk")));
        assertThat(titles()).containsExactly("Bus", "Focus", "Walk");
    }

    @Test
    void rejectedBatch() {
        var edits = List.of(new Rename(10, "Bus"), new Rename(20, "  "));
        assertThatThrownBy(() -> service.renameAll(edits))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(titles()).containsExactly("Commute", "Focus", "Run");
    }

    @Test
    void appendTrack() {
        service.append(10, "Snow");
        assertThat(db.queryForList("select name from track where playlist_id = 10", String.class))
                .containsExactlyInAnyOrder("Rain", "Fog", "Snow");
        assertThat(db.queryForObject("select count(*) from track", Long.class)).isEqualTo(4L);
    }

    @Test
    void libraryBudget() {
        var statistics = emf.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        var rows = service.library();
        long statements = statistics.getPrepareStatementCount();
        assertThat(rows).containsExactly(
                new Summary(10, "Commute", 2),
                new Summary(20, "Focus", 0),
                new Summary(30, "Run", 1));
        assertThat(statements).as("SQL statements for library()").isBetween(1L, 2L);
    }
}
