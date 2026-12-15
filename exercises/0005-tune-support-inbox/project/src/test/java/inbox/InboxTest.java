package inbox;

import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = InboxTest.App.class, properties = "inbox.max-size=20")
@AutoConfigureMockMvc
class InboxTest {
    @SpringBootApplication
    static class App {}

    @Autowired MockMvc mvc;
    @Autowired Inbox inbox;
    @Autowired JdbcTemplate db;
    @Autowired EntityManagerFactory emf;

    private static final String URL = "/queues/7/tickets?day=2026-10-17&size=";

    @BeforeEach
    void seed() {
        db.update("delete from ticket");
        db.update("""
            insert into ticket (id, queue_id, state, created_at, subject, body)
            select x, 7, 'OPEN', timestamp '2026-10-17 09:00', concat('T', x), repeat('x', 240)
            from system_range(1, 2000)
            """);
        db.update("""
            insert into ticket (id, queue_id, state, created_at, subject, body) values
            (2001, 8, 'OPEN', '2026-10-17 19:00', 'Other queue', ''),
            (2002, 7, 'CLOSED', '2026-10-17 20:00', 'Closed', ''),
            (2003, 7, 'OPEN', '2026-10-18 00:00', 'Tomorrow', ''),
            (2004, 7, 'OPEN', '2026-10-17 08:00', 'Earlier', '')
            """);
    }

    @Test
    void validRequest() throws Exception {
        mvc.perform(get(URL + 2))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                    [{"id":2000,"subject":"T2000"},{"id":1999,"subject":"T1999"}]
                    """, org.springframework.test.json.JsonCompareMode.STRICT));
    }

    @Test
    void rowBudget() {
        var stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        var rows = inbox.newest(7, LocalDate.parse("2026-10-17"), 20);
        assertThat(rows).hasSize(20);
        assertThat(rows.getFirst()).isEqualTo(new Inbox.Row(2000, "T2000"));
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
        assertThat(stats.getEntityLoadCount()).as("entities loaded for 20 rows").isLessThanOrEqualTo(20);
    }

    @Test
    void configuredMaximum() throws Exception {
        expectBadSize(21);
    }

    @Test
    void invalidMinimum() throws Exception {
        expectBadSize(0);
    }

    private void expectBadSize(int size) throws Exception {
        mvc.perform(get(URL + size))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SIZE"));
    }
}
