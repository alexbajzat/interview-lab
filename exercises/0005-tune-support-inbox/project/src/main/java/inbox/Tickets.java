package inbox;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface Tickets extends JpaRepository<Ticket, Long> {
    @Query("""
        select t from Ticket t
        where t.queueId = :queueId and t.state = 'OPEN'
          and t.createdAt >= :start and t.createdAt < :end
        order by t.createdAt desc, t.id desc
        """)
    List<Ticket> open(long queueId, LocalDateTime start, LocalDateTime end);
}
