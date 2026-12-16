package shop;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface Bookings extends JpaRepository<Booking, Long> {
    List<Booking> findByBayAndStartsGreaterThanEqualAndStartsLessThanOrderByStarts(
            long bay, Instant from, Instant until);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select b from Booking b
         where b.bay = :bay and b.starts between :start and :end
        """)
    List<Booking> conflicts(long bay, Instant start, Instant end);
}
