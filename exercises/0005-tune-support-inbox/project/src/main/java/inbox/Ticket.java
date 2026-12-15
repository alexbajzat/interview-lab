package inbox;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class Ticket {
    @Id Long id;
    long queueId;
    String state;
    LocalDateTime createdAt;
    String subject;
    String body;

    protected Ticket() {}
}
