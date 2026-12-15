package inbox;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Inbox {
    public record Row(long id, String subject) {}

    private final Tickets tickets;

    public Inbox(Tickets tickets) {
        this.tickets = tickets;
    }

    @Transactional(readOnly = true)
    public List<Row> newest(long queueId, LocalDate day, int size) {
        return tickets.open(queueId, day.atStartOfDay(), day.plusDays(1).atStartOfDay())
                .stream()
                .limit(size)
                .map(ticket -> new Row(ticket.id, ticket.subject))
                .toList();
    }
}
