package shop;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(indexes = @Index(name = "bay_start", columnList = "bay, starts"))
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    long bay;
    Instant starts;
    Instant ends;

    protected Booking() {}

    public Booking(long bay, Instant starts, Instant ends) {
        this.bay = bay;
        this.starts = starts;
        this.ends = ends;
    }
}
