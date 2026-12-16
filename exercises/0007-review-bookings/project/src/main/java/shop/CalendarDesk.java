package shop;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class CalendarDesk {
    private final Bookings bookings;

    CalendarDesk(Bookings bookings) {
        this.bookings = bookings;
    }

    public List<Booking> startingOn(long bay, LocalDate day, ZoneId shop) {
        return bookings.findByBayAndStartsGreaterThanEqualAndStartsLessThanOrderByStarts(
                bay, day.atStartOfDay(shop).toInstant(), day.plusDays(1).atStartOfDay(shop).toInstant());
    }

    public static class BayBusy extends RuntimeException {
        BayBusy(long bay) {
            super("No availability for bay " + bay);
        }
    }

    @Transactional
    public long book(long bay, LocalDateTime local, ZoneId shop, int minutes) {
        if (minutes < 15 || minutes > 180
                || !local.equals(local.truncatedTo(ChronoUnit.MINUTES))) {
            throw new IllegalArgumentException("Invalid appointment");
        }

        Instant start = local.atZone(shop).toInstant();
        Instant end = local.plusMinutes(minutes).atZone(shop).toInstant();
        if (!bookings.conflicts(bay, start, end).isEmpty()) {
            throw new BayBusy(bay);
        }

        return bookings.save(new Booking(bay, start, end)).id;
    }
}
