package shop;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface Bookings extends JpaRepository<Booking, Long> {
    List<Booking> findByBayAndStartsGreaterThanEqualAndStartsLessThanOrderByStarts(
            long bay, Instant from, Instant until);
}
